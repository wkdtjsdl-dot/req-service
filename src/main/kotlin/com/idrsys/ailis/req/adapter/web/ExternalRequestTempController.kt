package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.payload.SaveRequestByExternalRequestId
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.dto.response.RequestResponse
import com.idrsys.ailis.req.application.usecase.ExternalRequestTempUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/rbs/api-requests")
@Tag(name = "ExternalRequestTempController", description = "연동 의뢰 임시 저장소 Controller")
class ExternalRequestTempController(
    private val externalRequestTempUseCase: ExternalRequestTempUseCase
) {
    @GetMapping
    @Operation(summary = "getExternalRequestInfoPage", description = "연동 의뢰 관리 목록")
    suspend fun getExternalRequestInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExternalRequestSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExternalRequestResponse> {
        return externalRequestTempUseCase.getExternalRequestPage(searchParam, pageable)
    }

    @GetMapping("/{custTstCd}/{custTstReqNo}")
    @Operation(summary = "getExternalRequestDetail", description = "연동 의뢰 단건 조회")
    suspend fun getExternalRequestDetail(
        @PathVariable custTstCd: String,
        @PathVariable custTstReqNo: String,
    ): RequestResponse {
        return externalRequestTempUseCase.getExternalRequestDetail(custTstCd, custTstReqNo)
    }

    @PostMapping("/search")
    @Operation(summary = "getExternalRequestDetail", description = "연동 의뢰 검색")
    suspend fun getExternalRequestList(
        @RequestBody searchParam: ApiRequestSearchParam,
    ): List<RequestResponse> {
        return externalRequestTempUseCase.getExternalRequestDetailList(searchParam)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "saveExternalRequest", description = "연동 의뢰 저장")
    suspend fun saveExternalRequest(
        @RequestBody externalRequest: SaveExternalRequestWrapper
    ): ExternalRequestResponse {
        return externalRequestTempUseCase.saveExternalRequest(externalRequest)
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "saveRequestByExternalRequest", description = "연동 의뢰 실제 의뢰 등록")
    suspend fun saveRequestByExternalRequest(
        @RequestBody stgIds: SaveRequestByExternalRequestId,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ExternalRequestResponse {
        return externalRequestTempUseCase.saveRequestByExternalRequest(stgIds, auth.adminId)
    }
}
