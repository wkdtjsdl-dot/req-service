package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstItemChargeUpdate
import com.idrsys.ailis.req.application.dto.request.billing.BillingRecalcCommand
import com.idrsys.ailis.req.application.dto.response.BillingRecalcResponse
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.usecase.BillingRecalcUseCase
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class BillingRecalcService(
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val salesServiceClient: SalesServicePort
) : BillingRecalcUseCase {

    @Transactional
    override suspend fun recalculateBillingCharges(
        command: BillingRecalcCommand,
        updater: String
    ): BillingRecalcResponse {
        // 1. 미청구 의뢰내역 + 기준수가 조회
        val unbilledItems = tstItemCustomRepository.findUnbilledTstItemsWithStndCharge(
            custCd = command.custCd,
            directAcctCd = command.directAcctCd,
            startDt = command.startDt,
            endDt = command.endDt
        )

        if (unbilledItems.isEmpty()) {
            return BillingRecalcResponse(
                totalCount = 0,
                updatedCount = 0,
                custChargeAppliedCount = 0,
                stndChargeAppliedCount = 0,
                skippedCount = 0
            )
        }

        // 2. cust_cd, tst_cd 목록 추출 -> sales-service 호출
        val custCds = unbilledItems.map { it.custCd }.distinct()
        val tstCds = unbilledItems.map { it.tstCd }.distinct()
        val minDt = unbilledItems.minOf { it.tstReqDt }
        val maxDt = unbilledItems.maxOf { it.tstReqDt }

        val custCharges = salesServiceClient.getCustCharges(custCds, tstCds, minDt, maxDt) ?: emptyList()

        // 3. custCd + tstCd 키로 그룹화
        val chargeMap = custCharges.groupBy { "${it.custCd}_${it.tstCd}" }

        // 4. 수가 적용 로직
        val updates = mutableListOf<TstItemChargeUpdate>()
        var custChargeApplied = 0
        var stndChargeApplied = 0
        var skipped = 0

        for (item in unbilledItems) {
            val key = "${item.custCd}_${item.tstCd}"

            // 의뢰일자가 적용기간에 포함되는 고객수가 찾기
            val custCharge = chargeMap[key]?.find { charge ->
                !item.tstReqDt.isBefore(charge.applyStartDt) &&
                !item.tstReqDt.isAfter(charge.applyEndDt)
            }

            data class ChargeResult(
                val stndPrice: BigDecimal,
                val supval: BigDecimal,
                val addtax: BigDecimal,
                val crcyCd: String,
                val demandCharge: BigDecimal
            )

            val (stndPrice, supval, addtax, crcyCd, demandCharge) = when {
                custCharge != null -> {
                    custChargeApplied++
                    ChargeResult(
                        stndPrice = custCharge.stndPrice?.toBigDecimal() ?: BigDecimal.ZERO,
                        supval = custCharge.supval?.toBigDecimal() ?: BigDecimal.ZERO,
                        addtax = custCharge.addtax?.toBigDecimal() ?: BigDecimal.ZERO,
                        crcyCd = custCharge.crcyCd,
                        demandCharge = custCharge.specialCharge.toBigDecimal()
                    )
                }
                item.stndChargeStndPrice != null -> {
                    stndChargeApplied++
                    ChargeResult(
                        stndPrice = item.stndChargeStndPrice,
                        supval = item.stndChargeSupval ?: BigDecimal.ZERO,
                        addtax = item.stndChargeAddtax ?: BigDecimal.ZERO,
                        crcyCd = item.crcyCd,
                        demandCharge = item.stndChargeStndPrice
                    )
                }
                else -> {
                    skipped++
                    continue
                }
            }

            updates.add(
                TstItemChargeUpdate(
                    tstItemId = item.tstItemId,
                    stndPrice = stndPrice,
                    supval = supval,
                    addtax = addtax,
                    crcyCd = crcyCd,
                    demandCharge = demandCharge
                )
            )
        }

        // 5. Bulk Update
        val updatedCount = tstItemCustomRepository.bulkUpdateCharges(updates, updater)

        return BillingRecalcResponse(
            totalCount = unbilledItems.size,
            updatedCount = updatedCount,
            custChargeAppliedCount = custChargeApplied,
            stndChargeAppliedCount = stndChargeApplied,
            skippedCount = skipped
        )
    }
}
