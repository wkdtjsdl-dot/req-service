package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestConfirmCommand
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/rbs/requests")
@Tag(name = "Request Controller", description = "의뢰 Controller")
class TstRequestController(
    private val requestUseCase: TstRequestUseCase
) {
    @PostMapping("/save")
    @Operation(summary = "접수 검사의뢰 저장", description = "접수 검사의뢰 저장 (수진자 + 검체 + 검사항목 + 참조항목)")
    suspend fun saveTstRequest(
        @Valid @RequestBody command: TstRequestSaveCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstRequestDetailResponse {
        return requestUseCase.saveTstRequest(command, auth.adminId)
    }

    @PutMapping("{tstReqDt}/{tstReqNo}/confirm")
    @Operation(summary = "접수 검사의뢰 확정", description = "접수 검사의뢰 확정 (수진자 + 검체 + 검사항목 + 참조항목)")
    suspend fun confirmTstRequest(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
        @Valid @RequestBody command: TstRequestConfirmCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstRequestDetailResponse {
        return requestUseCase.confirmTstRequest(tstReqDt,tstReqNo,command, auth.adminId)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "getRequestDetail", description = "접수 검사의뢰 조회")
    suspend fun findTstRequestByTstReqDtAndTstReqNo(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): TstRequestDetailResponse {
        return requestUseCase.findTstRequestByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteTstRequests", description = "접수 검사의뢰 삭제")
    suspend fun deleteTstRequests(
        @RequestBody searchParams: List<TstRequestSearchParam>,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        return requestUseCase.deleteTstRequests(searchParams, auth.adminId)
    }
}