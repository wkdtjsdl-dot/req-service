package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.response.AmtChgListResponse
import com.idrsys.ailis.req.application.dto.response.ApprovalLineResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.amtChg.AmtChgCustomRepository
import com.idrsys.ailis.req.application.usecase.AmtChgUseCase
import com.idrsys.ailis.req.shared.mapper.AmtChgMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
@Transactional(readOnly = true)
class AmtChgService(
    private val amtChgCustomRepository: AmtChgCustomRepository,
    private val amtChgMapper: AmtChgMapper,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort
) : AmtChgUseCase {

    override suspend fun getAmtChgPage(
        searchParam: AmtChgSearchParam,
        pageable: Pageable
    ): Page<AmtChgListResponse> {
        val finalSearchParam = enrichSearchParam(searchParam)

        val total = amtChgCustomRepository.countAmtChgs(finalSearchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val amtChgList = amtChgCustomRepository.findAmtChgList(finalSearchParam, pageable)
        val enrichedList = enrichAmtChgInfoList(amtChgList)

        return PageImpl(
            enrichedList.map(amtChgMapper::toListResponse).map { response ->
                val info = enrichedList.first { it.amtChgId == response.amtChgId }
                response.copy(
                    custNm = info.custNm,
                    directCustNm = info.directCustNm,
                    demandCharge = info.demandCharge,
                    priceChangeNm = info.priceChangeNm,
                    lastApprStatNm = info.lastApprStatNm,
                    apprLvlNm = info.apprLvlNm,
                    creatorNm = info.creatorNm
                )
            },
            pageable,
            total
        )
    }

    @Transactional
    override suspend fun approveAmtChg(amtChgId: String, apprMemo: String?, userId: String) {
        // TODO: Implement approval logic
        // 1. Find AmtChg by ID
        // 2. Validate current approval status
        // 3. Update approval status/sequence
    }

    override suspend fun getApprovalLine(userId: String, apprDocTypeCd: String): List<ApprovalLineResponse> {
        // 1. base-service에서 승인라인 조회
        val approvalLines = baseServicePort.getApprovalLine(userId, apprDocTypeCd) ?: emptyList()

        if (approvalLines.isEmpty()) return emptyList()

        // 2. 승인자 ID 목록으로 사용자 정보 조회
        val userIds = approvalLines.map { it.apprPersonEmpNo }
        val users = baseServicePort.getUsersByIds(userIds) ?: emptyList()
        val userMap = users.associateBy { it.userId }

        // 3. 직책코드 변환을 위한 시스템 코드 조회
        val codeMap = baseServicePort.getChildrenSystemCodes(listOf("JP")) ?: emptyMap()
        val jbpoCodeMap = codeMap["JP"]?.associate { it.cd to it.cdNm } ?: emptyMap()

        // 4. 응답 조합
        return approvalLines.map { line ->
            val user = userMap[line.apprPersonEmpNo]
            ApprovalLineResponse(
                apprSeq = line.apprSeq,
                apprPersonEmpNo = line.apprPersonEmpNo,
                deptNm = user?.dept?.deptNm,
                userNm = user?.userNm ?: line.apprPersonEmpNo,
                jbpoNm = user?.jbpoCd?.let { jbpoCodeMap[it] }
            )
        }
    }

    private suspend fun enrichSearchParam(searchParam: AmtChgSearchParam): AmtChgSearchParam {
        var directCds = emptyList<String>()
        var custCds = emptyList<String>()
        var creators = emptyList<String>()

        // 직접거래처 자동완성 검색
        if (!searchParam.directCdNm.isNullOrBlank()) {
            directCds = (salesServicePort.getDirectAcctAutoCompleteList(
                directAcctCdNm = searchParam.directCdNm
            ) ?: emptyList()).mapNotNull { it.directAcctCd }.distinct()
        }

        // 재위탁거래처 자동완성 검색
        if (!searchParam.custCdNm.isNullOrBlank()) {
            val custResponses = salesServicePort.getCustList(
                custCdNm = searchParam.custCdNm
            ) ?: emptyList()
            custCds = custResponses.map { it.custCd }.distinct()
        }

        // 등록자 자동완성 검색
        if (!searchParam.creatorIdNm.isNullOrBlank()) {
            val userResponses = baseServicePort.getUserAutoCompleteList(
                creatorNm = searchParam.creatorIdNm
            ) ?: emptyList()
            creators = userResponses.mapNotNull { it.userId }.distinct()
        }

        return if (directCds.isEmpty() && custCds.isEmpty() && creators.isEmpty()) {
            searchParam
        } else {
            searchParam.copy(
                directCds = directCds,
                custCds = custCds,
                creators = creators
            )
        }
    }

    private suspend fun enrichAmtChgInfoList(amtChgList: List<AmtChgInfo>): List<AmtChgInfo> {
        if (amtChgList.isEmpty()) return emptyList()

        // 1. custNm, directCustNm enrichment
        val allCustCds = (amtChgList.mapNotNull { it.custCd } +
                amtChgList.mapNotNull { it.directAcctCd }).distinct()
        val custMap = if (allCustCds.isNotEmpty()) {
            (salesServicePort.getCustList(custCds = allCustCds) ?: emptyList())
                .associate { it.custCd to it.custNm }
        } else {
            emptyMap()
        }

        // 2. demandCharge enrichment (고객수가)
        val custCdTstCdPairs = amtChgList
            .filter { it.custCd != null }
            .map { it.custCd!! to it.tstCd }
            .distinct()
        val demandChargeMap = fetchDemandCharges(amtChgList)

        // 3. 공통코드명 변환
        val codeMap = baseServicePort.getChildrenSystemCodes(
            listOf("PRCH", "LAST", "APLV")
        ) ?: emptyMap()
        val priceChangeCodeMap = codeMap["PRCH"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        val lastApprStatCodeMap = codeMap["LAST"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        val apprLvlCodeMap = codeMap["APLV"]?.associate { it.cd to it.cdNm } ?: emptyMap()

        // 4. creatorNm enrichment
        val creatorIds = amtChgList.map { it.creator }.distinct()
        val userMap = if (creatorIds.isNotEmpty()) {
            (baseServicePort.getUsersByIds(creatorIds) ?: emptyList())
                .associate { it.userId to it.userNm }
        } else {
            emptyMap()
        }

        // 5. Combine all enrichments
        return amtChgList.map { info ->
            val demandKey = "${info.custCd}:${info.tstCd}"
            val demandCharge = demandChargeMap[demandKey]
                ?: info.stndPrice ?: BigDecimal.ZERO

            info.copy(
                custNm = custMap[info.custCd],
                directCustNm = custMap[info.directAcctCd],
                demandCharge = demandCharge,
                priceChangeNm = info.priceChangeCd?.let { priceChangeCodeMap[it] },
                lastApprStatNm = info.lastApprStatCd?.let { lastApprStatCodeMap[it] },
                apprLvlNm = info.apprLvlCd?.let { apprLvlCodeMap[it] },
                creatorNm = userMap[info.creator]
            )
        }
    }

    private suspend fun fetchDemandCharges(amtChgList: List<AmtChgInfo>): Map<String, BigDecimal> {
        val grouped = amtChgList
            .filter { it.custCd != null }
            .groupBy { it.custCd!! }

        if (grouped.isEmpty()) return emptyMap()

        val result = mutableMapOf<String, BigDecimal>()

        for ((custCd, items) in grouped) {
            val tstCds = items.map { it.tstCd }.distinct()
            val tstReqDts = items.map { it.tstReqDt }
            val minDt = tstReqDts.min()
            val maxDt = tstReqDts.max()

            val charges = try {
                salesServicePort.getCustCharges(
                    custCds = listOf(custCd),
                    tstCds = tstCds,
                    startDt = minDt,
                    endDt = maxDt
                ) ?: emptyList()
            } catch (_: Exception) {
                emptyList()
            }

            val chargeMap = charges.associate { it.tstCd to it.specialCharge.toBigDecimal() }

            for (item in items) {
                val key = "${custCd}:${item.tstCd}"
                val specialCharge = chargeMap[item.tstCd]
                if (specialCharge != null && specialCharge > BigDecimal.ZERO) {
                    result[key] = specialCharge
                }
                // else: leave unmapped → caller will fall back to stndPrice
            }
        }

        return result
    }
}
