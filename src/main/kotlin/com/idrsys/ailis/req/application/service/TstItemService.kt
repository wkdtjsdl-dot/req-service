package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstItemListInfo
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseResponse
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingResponse
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.TstItemListResponse
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import com.idrsys.ailis.req.shared.mapper.TstItemMapper
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = false)
class TstItemService(
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val spcmCustomRepository: SpcmCustomRepository,
    private val tstItemMapper: TstItemMapper,
    private val salesServiceClient: SalesServicePort,
    private val baseServiceClient: BaseServicePort,
) : TstItemUseCase {

    // 검사의뢰등록, 검사의뢰조회 공통 inner 조회조건
    private suspend fun enrichSearchParamWithCustCds(
        searchParam: TstItemSearchParam,
    ): TstItemSearchParam {
        var custCdsFromCust = emptyList<String>()
        var directAcctCdsFromCust = emptyList<String>()
        var directAcctCdsFromAutoComplete = emptyList<String>()
        var creators = emptyList<String>()

        // 1. directAcct autocomplete (directAcctCdNm) - 직접거래처 자동완성
        if (!searchParam.directAcctCdNm.isNullOrBlank()) {
            directAcctCdsFromAutoComplete = (salesServiceClient.getDirectAcctAutoCompleteList(
                directAcctCdNm = searchParam.directAcctCdNm
            ) ?: emptyList()).mapNotNull { it.directAcctCd }.distinct()
        }

        // 2. sales custmst inner (custCdNm) - 재위탁거래처 자동완성
        if (!searchParam.custCdNm.isNullOrBlank()) {
            val custIdResponses = salesServiceClient.getCustList(
                custCdNm = searchParam.custCdNm,
            ) ?: emptyList()
            custCdsFromCust = custIdResponses.mapNotNull { it.custCd }
            directAcctCdsFromCust = custIdResponses.mapNotNull { it.directAcctCd }
        }

        // 3. custMst 조건조회로 모은 custCds 취합, directAcct autocomplete + custMst 조건조회로 가져온 directAcctCds 취합
        val allCustCds = custCdsFromCust.distinct()
        val allDirectAcctCds = (directAcctCdsFromAutoComplete + directAcctCdsFromCust).distinct()

        // 4. 등록자 자동완성 미선택 like 검색시 userAutoCompleteList 통해 creators 만듬
        if (!searchParam.creatorNm.isNullOrBlank()) {
            val userAutoCompleteResponses = baseServiceClient.getUserAutoCompleteList(
                creatorNm = searchParam.creatorNm
            ) ?: emptyList()
            creators = userAutoCompleteResponses.mapNotNull { it.userId }.distinct()
        }

        // 5. 조건이 하나라도 있으면 searchParam에 반영
        return if (allCustCds.isEmpty() && allDirectAcctCds.isEmpty() && creators.isEmpty()) {
            searchParam
        } else {
            searchParam.copy(
                custCds = allCustCds,
                directAcctCds = allDirectAcctCds,
                creators = creators
            )
        }
    }

    // 환자 목록에 고객/영업소 정보 치환
    private suspend fun enrichPatientsWithCustomerInfo(tstItems: List<TstItemListInfo>): List<TstItemListInfo> {
        if (tstItems.isEmpty()) return emptyList()

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (tstItems.map { it.directAcctCd } + tstItems.map { it.custCd }).distinct()

        // 조회된 unique 값들의 nm 치환용으로 재호출
        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        // sals-service cust_mst custCd-custNm 맵핑
        val custMap = custResponses.associate { it.custCd to it.custNm }

        // sals-service cust_mst bzoffiCd list 추출
        val bzoffiCds = custResponses.mapNotNull { it.bzoffiCd }.distinct()

        // base-service deptCd-deptNm 맵핑
        if (bzoffiCds.isNotEmpty()) {
            baseServiceClient.getDepartmentsByIds(bzoffiCds)
                ?.associate { it.deptCd to it.deptNm }  // Map: bzoffiCd -> bzoffiNm (deptNm)
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // directAcctCd -> directAcctNm, custCd -> custNm 치환
        return tstItems.map { tstItem ->

            tstItem.copy(
                directAcctNm = custMap[tstItem.directAcctCd],
                custNm = custMap[tstItem.custCd],
            )
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getTstItemPage(searchParam: TstItemSearchParam, pageable: Pageable): Page<TstItemListResponse> {
        val finalSearchParam = enrichSearchParamWithCustCds(searchParam)

        // 전체 건수 조회
        val total = tstItemCustomRepository.countTstItems(finalSearchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 페이징된 데이터 조회
        val tstItems = tstItemCustomRepository.findTstItems(finalSearchParam, pageable)
        val enrichedTstItems = enrichPatientsWithCustomerInfo(tstItems)

        // PageImpl 생성 후 반환
        return PageImpl(
            enrichedTstItems.map(tstItemMapper::toListResponse),
            pageable,
            total
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getTstItemsByPatient(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemResponse> {
        val items = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        return items.map { tstItemMapper.toResponse(it) }
    }

    override suspend fun deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: TstItemDeleteCommand,
        worker: String
    ) {
        // Extract tstCds from command
        val tstCds = command.tstItems.map { it.tstCd }
        // 1. 의뢰일자, 의뢰번호 검사항목 조회
        val allTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

        // 2. 선택한 검사만 취합
        val selectedItems = allTstItems.filter { it.tstCd in tstCds }

        // 3. 유효성 검사
        if (selectedItems.size != tstCds.size) {
            val foundCodes = selectedItems.map { it.tstCd }.toSet()
            val missingCodes = tstCds.filter { it !in foundCodes }
            throw UserDefinedException(
                "NOT_FOUND",
                "Test items not found: ${missingCodes.joinToString(", ")}"
            )
        }

        // 4. 유효성 검사
        val invalidItems = selectedItems.filter { it.tstReqStatCd != "RQST_W" }
        if (invalidItems.isNotEmpty()) {
            val invalidCodes = invalidItems.map { it.tstCd }.joinToString(", ")
            throw UserDefinedException(
                "INVALID_STATUS",
                "Test items with invalid status (must be RQST_W): $invalidCodes"
            )
        }

        // 5. spcmCd distinct
        val uniqueSpcmCds = selectedItems
            .mapNotNull { it.spcmCd }  // Filter out null spcmCd
            .distinct()

        // 6. 검체, 자식테이블, 우선 삭제 , in 절 삭제
        if (uniqueSpcmCds.isNotEmpty()) {
            spcmCustomRepository.deleteByTstReqDtAndTstReqNoAndSpcmCds(tstReqDt, tstReqNo, uniqueSpcmCds)
        }

        // 7. 검사항목 삭제, in 절 삭제
        tstItemCustomRepository.deleteByTstReqDtAndTstReqNoAndTstCds(tstReqDt, tstReqNo, tstCds)
    }

    // --- Unbilled Demand (Inner API) ---
    override fun getUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        return tstItemCustomRepository.findUnbilledDemandSummary(searchParam)
    }

    // --- Billing Request (Inner API) ---
    override fun getBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail> {
        return tstItemCustomRepository.findBillingRequests(searchParam)
    }

    // --- TstItem Closing (Inner API) ---
    @Transactional
    override suspend fun updateClosingInfo(
        request: TstItemClosingRequest,
        closingUser: String
    ): TstItemClosingResponse {
        val updatedCount = tstItemCustomRepository.bulkUpdateClosingInfo(
            directAcctCd = request.directAcctCd,
            startDt = request.startDt,
            endDt = request.endDt,
            closingSupval = request.closingSupval,
            closingAddtax = request.closingAddtax,
            closingDemandCharge = request.closingDemandCharge,
            exrtId = request.exrtId,
            closingMemo = request.closingMemo,
            closingUser = closingUser
        )

        return TstItemClosingResponse(
            updatedCount = updatedCount,
            directAcctCd = request.directAcctCd
        )
    }

    @Transactional
    override suspend fun releaseClosingInfo(
        request: TstItemClosingReleaseRequest,
        updater: String
    ): TstItemClosingReleaseResponse {
        val releasedCount = tstItemCustomRepository.bulkReleaseClosingInfo(
            directAcctCd = request.directAcctCd,
            startDt = request.startDt,
            endDt = request.endDt,
            updater = updater
        )

        return TstItemClosingReleaseResponse(
            releasedCount = releasedCount,
            directAcctCd = request.directAcctCd
        )
    }
}