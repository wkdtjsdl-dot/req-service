package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstItemChargeUpdate
import com.idrsys.ailis.req.application.dto.request.billing.BillingRecalcCommand
import com.idrsys.ailis.req.application.dto.response.BillingRecalcResponse
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstRepository
import com.idrsys.ailis.req.application.usecase.BillingRecalcUseCase
import com.idrsys.ailis.req.shared.mapper.TstItemHstMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class BillingRecalcService(
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val salesServiceClient: SalesServicePort,
    private val tstItemHstMapper: TstItemHstMapper,
    private val tstItemHstRepository: TstItemHstRepository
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
            )
        }

        // 2. cust_cd, tst_cd 목록 추출 -> sales-service 호출
        val custCds = unbilledItems.map { it.custCd }.distinct()
        val tstCds = unbilledItems.map { it.tstCd }.distinct()
        val minDt = unbilledItems.minOf { it.tstReqDt }
        val maxDt = unbilledItems.maxOf { it.tstReqDt }

        val custCharges = salesServiceClient.getCustCharges(custCds, tstCds, minDt, maxDt) ?: emptyList()

        // 고객마스터에 존재하지 않는 거래처코드 검증
        val returnedCustCds = custCharges.map { it.custCd }.toSet()
        val missingCustCds = custCds.filter { it !in returnedCustCds }
        if (missingCustCds.isNotEmpty()) {
            throw IllegalStateException(
                "고객마스터(SCS_CUST_MST)에 존재하지 않는 거래처코드: $missingCustCds"
            )
        }

        // 3. custCd + tstCd 키로 그룹화 (수가 데이터가 없는 행은 제외)
        val chargeMap = custCharges
            .filter { it.tstCd != null }
            .groupBy { "${it.custCd}_${it.tstCd}" }

        // 4. 수가 적용 로직 (국내/해외 거래처 분기)
        val foreignCustCds = custCharges.filter { it.frgnAcctYn }.map { it.custCd }.toSet()

        val updates = mutableListOf<TstItemChargeUpdate>()
        var custChargeApplied = 0
        var stndChargeApplied = 0

        for (item in unbilledItems) {
            val key = "${item.custCd}_${item.tstCd}"

            // 의뢰일자가 적용기간에 포함되는 고객수가 찾기
            val custCharge = chargeMap[key]?.find { charge ->
                charge.applyStartDt != null && charge.applyEndDt != null &&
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

            val isForeign = item.custCd in foreignCustCds

            val (stndPrice, supval, addtax, crcyCd, demandCharge) = if (isForeign) {
                // ── 해외 거래처: 반드시 고객수가 데이터만 사용 ──
                if (custCharge == null) {
                    throw IllegalStateException(
                        "해외 거래처 고객수가 미존재: custCd=${item.custCd}, tstCd=${item.tstCd}"
                    )
                }
                custChargeApplied++
                ChargeResult(
                    stndPrice = custCharge.stndPrice?.toBigDecimal() ?: BigDecimal.ZERO,
                    supval = custCharge.supval?.toBigDecimal() ?: BigDecimal.ZERO,
                    addtax = custCharge.addtax?.toBigDecimal() ?: BigDecimal.ZERO,
                    crcyCd = custCharge.crcyCd ?: "",
                    demandCharge = custCharge.specialCharge?.toBigDecimal() ?: BigDecimal.ZERO
                )
            } else {
                // ── 국내 거래처 ──
                // 기준수가 null인 경우 예외처리
                if (item.stndChargeStndPrice == null) {
                    throw IllegalStateException(
                        "국내 거래처 기준수가 미존재: custCd=${item.custCd}, tstCd=${item.tstCd}"
                    )
                }

                when {
                    custCharge != null -> {
                        custChargeApplied++
                        ChargeResult(
                            stndPrice = item.stndChargeStndPrice,
                            supval = custCharge.supval?.toBigDecimal() ?: BigDecimal.ZERO,
                            addtax = custCharge.addtax?.toBigDecimal() ?: BigDecimal.ZERO,
                            crcyCd = custCharge.crcyCd ?: "",
                            demandCharge = custCharge.specialCharge?.toBigDecimal() ?: BigDecimal.ZERO
                        )
                    }
                    else -> {
                        stndChargeApplied++
                        ChargeResult(
                            stndPrice = item.stndChargeStndPrice,
                            supval = item.stndChargeSupval ?: BigDecimal.ZERO,
                            addtax = item.stndChargeAddtax ?: BigDecimal.ZERO,
                            crcyCd = item.crcyCd,
                            demandCharge = item.stndChargeStndPrice
                        )
                    }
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

        // 6. TstItemHst 이력 기록
        if (updates.isNotEmpty()) {
            val updatedIds = updates.map { it.tstItemId }
            val updatedTstItems = tstItemCustomRepository.findTstItemsByIds(updatedIds)
            val now = LocalDateTime.now()
            val tstItemHsts = updatedTstItems.map { tstItemInfo ->
                tstItemHstMapper.toHstDomainFromInfo(tstItemInfo, "HST_M", "청구수가 재계산", updater, now)
            }
            tstItemHstRepository.saveAll(tstItemHsts)
        }

        return BillingRecalcResponse(
            totalCount = unbilledItems.size,
            updatedCount = updatedCount,
            custChargeAppliedCount = custChargeApplied,
            stndChargeAppliedCount = stndChargeApplied,
        )
    }
}
