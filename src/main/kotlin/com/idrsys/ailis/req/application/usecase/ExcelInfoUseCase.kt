package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.ExcelInfoListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ExcelInfoUseCase {
    suspend fun getExcelInfoPage(searchParam: ExcelInfoSearchParam, pageable: Pageable): Page<ExcelInfoListResponse>
}
