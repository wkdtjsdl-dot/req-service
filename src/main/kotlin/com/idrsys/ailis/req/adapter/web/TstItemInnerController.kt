package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseResponse
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingResponse
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/rbs/tst-items")
@Tag(name = "TstItemInnerController", description = "검사항목 Inner API Controller (for sales-service)")
class TstItemInnerController(
    private val tstItemUseCase: TstItemUseCase
) {

    @Operation(summary = "미청구 수요 집계 조회 (Inner API for sales-service)")
    @GetMapping("/unbilled-demands")
    suspend fun getUnbilledDemandSummary(
        @ParameterObject searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        return tstItemUseCase.getUnbilledDemandSummary(searchParam)
    }

    @Operation(summary = "청구 대상 의뢰내역 조회 (Inner API for sales-service)")
    @GetMapping("/billing-requests")
    fun getBillingRequests(
        @ParameterObject searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail> {
        return tstItemUseCase.getBillingRequests(searchParam)
    }

    @Operation(summary = "검사항목 마감 처리 (Inner API for sales-service)")
    @PostMapping("/closing")
    suspend fun updateClosingInfo(
        @RequestBody request: TstItemClosingRequest,
        @RequestHeader("X-Closing-User") closingUser: String
    ): TstItemClosingResponse {
        return tstItemUseCase.updateClosingInfo(request, closingUser)
    }

    @Operation(summary = "검사항목 마감 해제 (Inner API for sales-service)")
    @PostMapping("/closing/release")
    suspend fun releaseClosingInfo(
        @RequestBody request: TstItemClosingReleaseRequest,
        @RequestHeader("X-Updater") updater: String
    ): TstItemClosingReleaseResponse {
        return tstItemUseCase.releaseClosingInfo(request, updater)
    }
}
