package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.amtchg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.response.amtchg.AmtChgListResponse
import com.idrsys.ailis.req.application.usecase.amtchg.AmtChgUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/amt-chg")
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
}
