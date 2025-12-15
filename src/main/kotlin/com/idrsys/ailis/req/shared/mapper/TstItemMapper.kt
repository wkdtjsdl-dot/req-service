package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface TstItemMapper {
    @Mapping(target = "tstNm", source = "tstNm")
    @Mapping(target = "create_dtime", source = "tstItemInfo.createDtime")
    fun toResponse(tstItemInfo: TstItemInfo, tstNm: String): TstItemResponse
}
