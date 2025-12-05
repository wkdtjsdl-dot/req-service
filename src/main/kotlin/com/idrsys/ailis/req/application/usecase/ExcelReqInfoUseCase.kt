package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.excelreqinfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.excelreqinfo.ExcelReqInfoListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ExcelReqInfoUseCase {
    suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse>
}
