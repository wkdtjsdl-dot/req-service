package com.idrsys.ailis.req.application.required.repository.externalRequest

import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import org.springframework.data.domain.Pageable

interface ExternalRequestCustomRepository {
    suspend fun countExternalRequestInfos(searchParam: ExternalRequestSearchParam): Long
    suspend fun findExternalRequestInfos(searchParam: ExternalRequestSearchParam, pageable: Pageable): List<ExternalRequestListInfo>
}
