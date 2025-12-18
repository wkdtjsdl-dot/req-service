package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemRegisterCommand
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import com.idrsys.ailis.req.domain.model.TstItem
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface TstItemMapper {
    @Mapping(target = "tstNm", source = "tstNm")
    @Mapping(target = "create_dtime", source = "tstItemInfo.createDtime")
    fun toResponse(tstItemInfo: TstItemInfo, tstNm: String): TstItemResponse

    @Mappings(
        Mapping(target = "tstItemId", ignore = true),
        Mapping(target = "tstReqDt", source = "tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstReqNo"),
        Mapping(target = "tstCd", source = "command.tstCd"),
        Mapping(target = "tstReqPathCd", ignore = true),
        Mapping(target = "tstReqDivCd", source = "tstReqDivCd"),
        Mapping(target = "tstReqStatCd", constant = "RQST_RG"),
        Mapping(target = "spcmCd", source = "command.spcmCd"),
        Mapping(target = "emerYn", constant = "false"),
        Mapping(target = "retstNum", constant = "0"),
        Mapping(target = "tstStat1Cd", constant = ""),
        Mapping(target = "tstStat2Cd", constant = ""),
        Mapping(target = "tstRstTypeId", constant = ""),
        Mapping(target = "insurePrice", expression = "java(BigDecimal.ZERO)"),
        Mapping(target = "stndPrice", expression = "java(BigDecimal.ZERO)"),
        Mapping(target = "crcyCd", constant = "KRW"),
        Mapping(target = "demandCharge", expression = "java(BigDecimal.ZERO)"),
        Mapping(target = "supval", expression = "java(BigDecimal.ZERO)"),
        Mapping(target = "addtax", expression = "java(BigDecimal.ZERO)"),
        Mapping(target = "demandPriceUpdateYn", constant = "false"),
        Mapping(target = "demandPriceUpdateDtime", ignore = true),
        Mapping(target = "closingCd", ignore = true),
        Mapping(target = "closingDtime", ignore = true),
        Mapping(target = "exrtId", ignore = true),
        Mapping(target = "closingDemandCharge", ignore = true),
        Mapping(target = "closingSupval", ignore = true),
        Mapping(target = "closingAddtax", ignore = true),
        Mapping(target = "chargeChangeCd", ignore = true),
        Mapping(target = "closingMemo", ignore = true),
        Mapping(target = "closingUser", ignore = true),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    fun toDomain(
        command: TstItemRegisterCommand,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstReqDivCd: String,
        creator: String,
        now: LocalDateTime
    ): TstItem
}
