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
    val custCd: String? = null
)

/**
 * Unbilled demand summary (Inner API)
 *
 * Aggregated unbilled test item data grouped by customer
 */
data class UnbilledDemandSummary(
    val custCd: String,              // Customer code
    val custNm: String? = null,      // Customer name (requires join with base-service)
    val branchNm: String? = null,    // Branch name
    val stndPrice: BigDecimal,       // Sum of standard prices
    val supval: BigDecimal,          // Sum of supply values
    val addtax: BigDecimal,          // Sum of additional tax
    val demandCharge: BigDecimal,    // Sum of demand charges
    val requestCount: Int            // Count of test requests
)
