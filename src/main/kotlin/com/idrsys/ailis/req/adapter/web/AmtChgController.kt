package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgApproveRequest
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.response.AmtChgListResponse
import com.idrsys.ailis.req.application.dto.response.ApprovalLineResponse
import com.idrsys.ailis.req.application.usecase.AmtChgUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/amt-change")
@Tag(name = "AmtChgController", description = "금액변경 Controller")
class AmtChgController(
    private val amtChgUseCase: AmtChgUseCase
) {
    @GetMapping
    @Operation(summary = "getAmtChgPage", description = "금액변경 관리 목록")
    suspend fun getAmtChgList(
        @ParameterObject @Parameter(hidden = true) searchParam: AmtChgSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<AmtChgListResponse> {
        return amtChgUseCase.getAmtChgPage(searchParam, pageable)
    }

    @PostMapping("/approve")
    @Operation(summary = "approveAmtChg", description = "금액변경 승인")
    suspend fun approveAmtChg(
        @RequestBody request: AmtChgApproveRequest,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        amtChgUseCase.approveAmtChg(request.amtChgId, request.apprMemo, auth.adminId)
    }

    @GetMapping("/apprLine")
    @Operation(summary = "getApprovalLine", description = "승인라인 조회")
    suspend fun getApprovalLine(
        @RequestParam userId: String,
        @RequestParam apprDocTypeCd: String
    ): List<ApprovalLineResponse> {
        return amtChgUseCase.getApprovalLine(userId, apprDocTypeCd)
    }
}
