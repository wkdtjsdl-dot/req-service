package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoListResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ExcelReqInfoUseCase {
    suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse>

    fun getFilesByCustCd(custCd: String): Flow<ExcelInfoResponse>

    suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo>
}
