package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.refitem.RefItemSearchParam
import com.idrsys.ailis.req.application.dto.response.refitem.RefItemListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface RefItemUseCase {
    suspend fun getRefItemPage(searchParam: RefItemSearchParam, pageable: Pageable): Page<RefItemListResponse>
}
