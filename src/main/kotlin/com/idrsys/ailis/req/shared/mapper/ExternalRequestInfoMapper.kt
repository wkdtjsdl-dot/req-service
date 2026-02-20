package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface ExternalRequestInfoMapper {
    fun toListResponse(info: ExternalRequestListInfo): ExternalRequestResponse
}
