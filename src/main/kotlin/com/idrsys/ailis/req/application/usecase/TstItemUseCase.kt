package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstitem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.tstitem.TstItemListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TstItemUseCase {
    suspend fun getTstItemPage(searchParam: TstItemSearchParam, pageable: Pageable): Page<TstItemListResponse>
}
