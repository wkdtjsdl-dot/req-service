package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.response.AmtChgListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface AmtChgUseCase {
    suspend fun getAmtChgPage(searchParam: AmtChgSearchParam, pageable: Pageable): Page<AmtChgListResponse>
}
