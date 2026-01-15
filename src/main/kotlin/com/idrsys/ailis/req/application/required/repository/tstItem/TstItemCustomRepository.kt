package com.idrsys.ailis.req.application.required.repository.tstItem

import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.application.dto.query.TstItemListInfo
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.domain.model.TstItem
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstItemCustomRepository {
    // SELECT operations

    suspend fun findTstItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemInfo>
    suspend fun findTstItemsByTstReqDtAndTstReqNoPairs(tstReqDtAndTstReqNoPairs: List<Pair<LocalDate, Long>>): List<TstItemInfo>
    suspend fun countTstItems(searchParam: TstItemSearchParam): Long
    suspend fun findTstItems(searchParam: TstItemSearchParam, pageable: Pageable = Pageable.unpaged()): List<TstItemListInfo>

    // DELETE operations
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndTstCd(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndTstCds(tstReqDt: LocalDate, tstReqNo: Long, tstCds: List<String>): Int

    // Charge enrichment
    suspend fun fetchAndApplyCharges(tstItems: List<TstItem>)

    // --- Unbilled Demand (Inner API) ---
    /**
     * Find unbilled demand summary grouped by customer
     *
     * Business Rules:
     * - Only includes test items with closingCd = "CLCD_N" (unbilled)
     * - Aggregates amounts per customer
     * - Counts number of test requests per customer
     */
    fun findUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary>
}
