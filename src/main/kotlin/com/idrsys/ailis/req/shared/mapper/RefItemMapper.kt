package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import com.idrsys.ailis.req.application.dto.response.RefItemResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface RefItemMapper {
    @Mapping(target = "refNm", source = "refNm")
    fun toResponse(refItemInfo: RefItemInfo, refNm: String): RefItemResponse
}
