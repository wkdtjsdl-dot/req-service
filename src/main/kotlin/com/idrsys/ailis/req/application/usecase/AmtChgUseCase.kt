package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.amtchg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.response.amtchg.AmtChgListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface AmtChgUseCase {
    suspend fun getAmtChgPage(searchParam: AmtChgSearchParam, pageable: Pageable): Page<AmtChgListResponse>
}
