package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.excelinfo.ExcelInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.excelinfo.ExcelInfoListResponse
import com.idrsys.ailis.req.application.usecase.excelinfo.ExcelInfoUseCase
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
@RequestMapping("/api/rbs/excel-info")
@Tag(name = "ExcelInfoController", description = "엑셀정보 Controller")
class ExcelInfoController(
    private val excelInfoUseCase: ExcelInfoUseCase
) {
    @GetMapping
    @Operation(summary = "getExcelInfoPage", description = "엑셀정보 관리 목록")
    suspend fun getExcelInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExcelInfoSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExcelInfoListResponse> {
        return excelInfoUseCase.getExcelInfoPage(searchParam, pageable)
    }
}
