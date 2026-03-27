package com.idrsys.ailis.req.application.usecase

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
import com.idrsys.ailis.req.application.dto.response.TestRequestExcelResponse
import com.idrsys.ailis.req.application.dto.response.TstItemListResponse
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstItemUseCase {
    suspend fun getTstItemPage(searchParam: TstItemSearchParam, pageable: Pageable): Page<TstItemListResponse>

    suspend fun getTstItemExcelList(searchParam: TstItemSearchParam): List<TestRequestExcelResponse>

    suspend fun getTstItemsByPatient(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemResponse>

    suspend fun deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: TstItemDeleteCommand,
        worker: String
    )

    // --- Unbilled Demand (Inner API) ---
    /**
     * Get unbilled demand summary (Inner API for sales-service)
     *
     * Business Rules:
     * - Only includes test items with closingCd = "CLCD_N" (unbilled)
     * - Aggregates amounts per customer
     * - Counts number of test requests per customer
     */
    fun getUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary>

    // --- Billing Request (Inner API) ---
    /**
     * Get billing request details (Inner API for sales-service)
     *
     * Business Rules:
     * - Returns individual test item records (non-aggregated)
     * - Filters by directAcctCd and date range
     * - Optionally filters by closingCd
     */
    fun getBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail>

    // --- TstItem Closing (Inner API) ---
    /**
     * Update closing information for test items (Inner API for sales-service)
     *
     * Business Rules:
     * - Only updates test items with closingCd = "CLCD_N" (unbilled)
     * - Sets closingCd = "CLCD_Y" and closing-related fields
     * - Called when demand is created
     */
    suspend fun updateClosingInfo(
        request: TstItemClosingRequest,
        closingUser: String
    ): TstItemClosingResponse

    /**
     * Release closing information for test items (Inner API for sales-service)
     *
     * Business Rules:
     * - Only releases test items with closingCd = "CLCD_Y" (billed)
     * - Sets closingCd = "CLCD_N" and clears closing-related fields
     * - Called when demand is cancelled
     */
    suspend fun releaseClosingInfo(
        request: TstItemClosingReleaseRequest,
        updater: String
    ): TstItemClosingReleaseResponse

    // --- LIMS 상태 조회/변경 (Inner API) ---
    suspend fun getTstItemStatus(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): String?

    suspend fun updateTstItemStatus(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, statusCd: String, updater: String)

    suspend fun updateTstItemTat(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, tat: LocalDate, updater: String)
}
