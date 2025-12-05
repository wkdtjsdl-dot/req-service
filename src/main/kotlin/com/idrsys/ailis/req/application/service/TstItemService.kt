package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.tstitem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.tstitem.TstItemListResponse
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TstItemService(
    // TODO: Inject TstItemCustomRepository when created
    // TODO: Inject TstItemMapper when created
) : TstItemUseCase {
    override suspend fun getTstItemPage(searchParam: TstItemSearchParam, pageable: Pageable): Page<TstItemListResponse> {
        // TODO: Implement after creating TstItemCustomRepository and TstItemMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}