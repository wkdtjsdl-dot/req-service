package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.excelreqinfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.excelreqinfo.ExcelReqInfoListResponse
import com.idrsys.ailis.req.application.usecase.ExcelReqInfoUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ExcelReqInfoService(
    // TODO: Inject ExcelReqInfoCustomRepository when created
    // TODO: Inject ExcelReqInfoMapper when created
) : ExcelReqInfoUseCase {
    override suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse> {
        // TODO: Implement after creating ExcelReqInfoCustomRepository and ExcelReqInfoMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}
