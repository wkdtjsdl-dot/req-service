package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelReqInfoCustomRepository
import com.idrsys.ailis.req.application.usecase.ExcelReqInfoUseCase
import com.idrsys.ailis.req.shared.mapper.ExcelInfoMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ExcelReqInfoService(
    private val excelReqInfoCustomRepository: ExcelReqInfoCustomRepository,
    private val excelInfoMapper: ExcelInfoMapper
) : ExcelReqInfoUseCase {
    override suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse> {
        // TODO: Implement after creating ExcelReqInfoCustomRepository and ExcelReqInfoMapper
        return PageImpl(emptyList(), pageable, 0)
    }

    override fun getFilesByCustCd(custCd: String): Flow<ExcelInfoResponse> {
        return excelReqInfoCustomRepository.findFilesByCustCd(custCd)
            .map { excelInfoMapper.toResponse(it) }
    }

    override suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo> {
        return excelReqInfoCustomRepository.findRowsByExcelInfoId(excelInfoId)
    }
}
