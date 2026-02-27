package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.usecase.ExternalRequestTempUseCase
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
@RequestMapping("/api/inner/rbs/api-requests")
@Tag(name = "ExternalRequestTempController", description = "연동 의뢰 임시 저장소 Controller")
class ExternalRequestTempInnerController(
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "saveExternalRequest", description = "연동 의뢰 저장")
    suspend fun saveExternalRequest(
        @RequestBody externalRequest: SaveExternalRequestWrapper
    ): ExternalRequestResponse {
        return externalRequestTempUseCase.saveExternalRequest(externalRequest)
    }
}
