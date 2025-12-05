package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstitem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.tstitem.TstItemListResponse
import com.idrsys.ailis.req.application.usecase.tstitem.TstItemUseCase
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
@RequestMapping("/api/rbs/tst-item")
@Tag(name = "TstItemController", description = "검사항목 Controller")
class TstItemController(
    private val tstItemUseCase: TstItemUseCase
) {
    @GetMapping
    @Operation(summary = "getTstItemPage", description = "검사항목 관리 목록")
    suspend fun getTstItemList(
        @ParameterObject @Parameter(hidden = true) searchParam: TstItemSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<TstItemListResponse> {
        return tstItemUseCase.getTstItemPage(searchParam, pageable)
    }
}
