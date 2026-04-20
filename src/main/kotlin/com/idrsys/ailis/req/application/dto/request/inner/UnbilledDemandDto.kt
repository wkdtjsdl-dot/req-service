package com.idrsys.ailis.req.application.dto.request.inner

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Unbilled demand search parameters (Inner API)
 *
 * Used by sales-service to query unbilled test item aggregates
 */
data class UnbilledDemandSearchParam(
    val startDt: LocalDate,
    val endDt: LocalDate,
    val directAcctCds: List<String>? = null
)

/**
 * Unbilled demand summary (Inner API)
 *
 * Aggregated unbilled test item data grouped by customer
 */
data class UnbilledDemandSummary(
    val directAcctCd: String,        // Direct Acct code
    val demandType: String,          // 청구구분 (10: 일반, 30: 선수금)
    val stndPrice: BigDecimal,       // Sum of standard prices
    val supval: BigDecimal,          // Sum of supply values
    val addtax: BigDecimal,          // Sum of additional tax
    val demandCharge: BigDecimal,    // Sum of demand charges
    val requestCount: Int,           // Count of test requests
    val tstReqDivCd: String?,        // 의뢰구분코드 (e.g. RQDV_PR, RQDV_NR)
    val crcyCd: String?              // 통화코드 (e.g. CRCY_KRW, CRCY_USD)
)
