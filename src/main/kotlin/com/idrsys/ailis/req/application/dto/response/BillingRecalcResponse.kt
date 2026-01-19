package com.idrsys.ailis.req.application.dto.response

/**
 * Response DTO for billing charge recalculation result
 */
data class BillingRecalcResponse(
    val totalCount: Int,               // 전체 처리 대상 건수
    val updatedCount: Int,             // 실제 업데이트 건수
    val custChargeAppliedCount: Int,   // 고객수가 적용 건수
    val stndChargeAppliedCount: Int,   // 기준수가 적용 건수
    val skippedCount: Int              // 스킵 건수 (수가 없음)
)
