package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.excelinfo.ExcelInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.excelinfo.ExcelInfoListResponse
import com.idrsys.ailis.req.application.usecase.ExcelInfoUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ExcelInfoService(
    // TODO: Inject ExcelInfoCustomRepository when created
    // TODO: Inject ExcelInfoMapper when created
) : ExcelInfoUseCase {
    override suspend fun getExcelInfoPage(searchParam: ExcelInfoSearchParam, pageable: Pageable): Page<ExcelInfoListResponse> {
        // TODO: Implement after creating ExcelInfoCustomRepository and ExcelInfoMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}
