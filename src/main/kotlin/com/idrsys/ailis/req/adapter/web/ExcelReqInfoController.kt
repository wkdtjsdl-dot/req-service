package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.excelreqinfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.excelreqinfo.ExcelReqInfoListResponse
import com.idrsys.ailis.req.application.usecase.excelreqinfo.ExcelReqInfoUseCase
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
@RequestMapping("/api/rbs/excel-req-info")
@Tag(name = "ExcelReqInfoController", description = "엑셀 접수 정보 Controller")
class ExcelReqInfoController(
    private val excelReqInfoUseCase: ExcelReqInfoUseCase
) {
    @GetMapping
    @Operation(summary = "getExcelReqInfoPage", description = "엑셀 접수 정보 관리 목록")
    suspend fun getExcelReqInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExcelReqInfoSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExcelReqInfoListResponse> {
        return excelReqInfoUseCase.getExcelReqInfoPage(searchParam, pageable)
    }
}
