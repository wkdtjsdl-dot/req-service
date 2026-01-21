package com.idrsys.ailis.req.application.dto.request.inner

import java.math.BigDecimal
import java.time.LocalDate

/**
 * TstItem closing request (Inner API for sales-service)
 *
 * Used to update test items with closing information when demand is created
 */
data class TstItemClosingRequest(
    val directAcctCd: String,           // 직접거래처코드 (= custCd)
    val startDt: LocalDate,             // 의뢰시작일
    val endDt: LocalDate,               // 의뢰종료일
    val closingSupval: BigDecimal,      // 마감 공급가액
    val closingAddtax: BigDecimal,      // 마감 부가세
    val closingDemandCharge: BigDecimal,// 마감 청구수가
    val exrtId: Long? = null,           // 환율ID (선택)
    val closingMemo: String? = null     // 마감 메모 (선택)
)

/**
 * TstItem closing response (Inner API for sales-service)
 *
 * Returns the number of test items updated with closing information
 */
data class TstItemClosingResponse(
    val updatedCount: Int,
    val directAcctCd: String
)

/**
 * TstItem closing release request (Inner API for sales-service)
 *
 * Used to release test items from closing when demand is cancelled
 */
data class TstItemClosingReleaseRequest(
    val directAcctCd: String,           // 직접거래처코드 (= custCd)
    val startDt: LocalDate,             // 의뢰시작일
    val endDt: LocalDate                // 의뢰종료일
)

/**
 * TstItem closing release response (Inner API for sales-service)
 *
 * Returns the number of test items released from closing
 */
data class TstItemClosingReleaseResponse(
    val releasedCount: Int,
    val directAcctCd: String
)
