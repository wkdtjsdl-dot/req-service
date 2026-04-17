package com.idrsys.ailis.req.application.dto.request.inner

import io.swagger.v3.oas.annotations.Parameter
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Billing request search parameters (Inner API for sales-service)
 */
data class BillingRequestSearchParam(
    @Parameter(description = "의뢰 시작일", required = true)
    val startDt: LocalDate,

    @Parameter(description = "의뢰 종료일", required = true)
    val endDt: LocalDate,

    @Parameter(description = "직접거래처코드", required = true)
    val directAcctCd: String,

    @Parameter(description = "마감코드 (CLCD_Y: 마감, CLCD_N: 미마감)", required = false)
    val closingCd: String? = null,

    @Parameter(description = "의뢰구분코드 (RQDV_PR: 선수금, RQDV_NR: 일반)", required = false)
    val tstReqDivCd: String? = null,

    @Parameter(description = "통화코드 (CRCY_KRW, CRCY_USD 등)", required = false)
    val crcyCd: String? = null,

    @Parameter(description = "수금원장ID (특정 청구서의 의뢰내역 구분용)", required = false)
    val colledgerId: String? = null
)

/**
 * Billing request detail (Inner API for sales-service)
 *
 * Individual test item record for billing (non-aggregated)
 */
data class BillingRequestDetail(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstReqDivCd: String?,
    val custCd: String?,
    val patNm: String?,
    val hospChartNo: String?,
    val tstMediumCateCd: String?,
    val tstCd: String,
    val tstNm: String?,
    val stndPrice: BigDecimal,
    val supval: BigDecimal,
    val addTax: BigDecimal,
    val demandCharge: BigDecimal,
    val crcyCd: String?,
    val exrtPrice: BigDecimal?,
    val closingCd: String?,
    val closingSupval: BigDecimal?,
    val closingAddtax: BigDecimal?,
    val closingSpecialCharge: BigDecimal?,
    val discountRate: BigDecimal?,
    val creator: String,
    val createDtime: LocalDateTime,
    val closingMemo: String?
)
