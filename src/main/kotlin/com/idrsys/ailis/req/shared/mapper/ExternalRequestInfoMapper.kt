package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface ExternalRequestInfoMapper {
    fun toListResponse(info: ExternalRequestListInfo): ExternalRequestResponse

    fun toInfoResponse(info: ExternalRequestInfo): ExternalRequestResponse
}
