package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstRequest.TstReqeustSearchParam
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inner/rbs/requests")
@Tag(name = "Request Controller", description = "의뢰 inner Controller")
class TstRequestInnerController(
    private val requestUseCase: TstRequestUseCase
) {
    @PostMapping
    @Operation(summary = "getRequestList", description = "검사의뢰 리스트 조회")
    suspend fun findRequests(
        @RequestBody searchParams: List<TstReqeustSearchParam>,
    ): List<TstRequestDetailResponse> {
        return requestUseCase.findTstRequests(searchParams)
    }
}