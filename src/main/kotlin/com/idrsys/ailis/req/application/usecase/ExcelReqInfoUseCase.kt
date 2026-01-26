package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ExcelReqInfoUseCase {
    suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse>

    fun getFilesByCustCd(custCd: String): Flow<ExcelInfoResponse>

    suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo>

    /**
     * 엑셀 의뢰 등록 (확정)
     * - 의뢰번호를 채번하고 TstRequestService.saveTstRequest를 호출하여 rbs_patient에 등록
     * @param command 엑셀 의뢰 등록 Command
     * @param creator 등록자 ID
     * @return TstRequestSaveResponse (patientId, tstReqDt, tstReqNo)
     */
    suspend fun registerExcelRequest(command: ExcelReqInfoRegisterCommand, creator: String): TstRequestSaveResponse
}
