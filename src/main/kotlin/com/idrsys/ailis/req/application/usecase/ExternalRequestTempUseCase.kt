package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ExternalRequestTempUseCase {
    suspend fun getExternalRequestPage(searchParam: ExternalRequestSearchParam, pageable: Pageable): Page<ExternalRequestResponse>

    suspend fun saveExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse
}