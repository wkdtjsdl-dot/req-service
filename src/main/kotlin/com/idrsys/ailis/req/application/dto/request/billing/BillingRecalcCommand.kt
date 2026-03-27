package com.idrsys.ailis.req.application.dto.request.billing

import java.time.LocalDate

/**
 * Request DTO for billing charge recalculation
 */
data class BillingRecalcCommand(
    val custCd: String?,           // 거래처코드 (선택)
    val directAcctCd: String?,     // 직접거래처코드 (선택)
    val startDt: LocalDate,        // 청구기준일 시작
    val endDt: LocalDate           // 청구기준일 종료
)
