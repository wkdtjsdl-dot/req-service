package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.billing.BillingRecalcCommand
import com.idrsys.ailis.req.application.dto.response.BillingRecalcResponse
import com.idrsys.ailis.req.application.usecase.BillingRecalcUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/billing")
@Tag(name = "BillingRecalcController", description = "청구수가 재계산 Controller")
class BillingRecalcController(
    private val billingRecalcUseCase: BillingRecalcUseCase
) {
    @PostMapping("/recalculate")
    @Operation(summary = "recalculateBillingCharges", description = "미청구 의뢰내역 청구수가 재계산")
    suspend fun recalculateBillingCharges(
        @RequestBody command: BillingRecalcCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): BillingRecalcResponse {
        return billingRecalcUseCase.recalculateBillingCharges(command, auth.adminId)
    }
}
