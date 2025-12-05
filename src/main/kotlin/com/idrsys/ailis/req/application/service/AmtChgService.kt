package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.amtchg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.response.amtchg.AmtChgListResponse
import com.idrsys.ailis.req.application.usecase.AmtChgUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AmtChgService(
    // TODO: Inject AmtChgCustomRepository when created
    // TODO: Inject AmtChgMapper when created
) : AmtChgUseCase {
    override suspend fun getAmtChgPage(searchParam: AmtChgSearchParam, pageable: Pageable): Page<AmtChgListResponse> {
        // TODO: Implement after creating AmtChgCustomRepository and AmtChgMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}
