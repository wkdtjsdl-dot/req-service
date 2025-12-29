package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.domain.model.TstItem
import com.idrsys.ailis.req.domain.model.TstItemHst
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface TstItemHstMapper {
    @Mappings(
        Mapping(target = "tstItemHstId", constant = "null"),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyYn", constant = "false"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstReqDt", source = "tstItem.tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstItem.tstReqNo"),
        Mapping(target = "tstCd", source = "tstItem.tstCd"),
        Mapping(target = "tstReqPathCd", source = "tstItem.tstReqPathCd"),
        Mapping(target = "tstReqDivCd", source = "tstItem.tstReqDivCd"),
        Mapping(target = "tstReqStatCd", source = "tstItem.tstReqStatCd"),
        Mapping(target = "spcmCd", source = "tstItem.spcmCd"),
        Mapping(target = "emerYn", source = "tstItem.emerYn"),
        Mapping(target = "retstNum", source = "tstItem.retstNum"),
        Mapping(target = "tstStat1Cd", source = "tstItem.tstStat1Cd"),
        Mapping(target = "tstStat2Cd", source = "tstItem.tstStat2Cd"),
        Mapping(target = "tstRstTypeId", source = "tstItem.tstRstTypeId"),
        Mapping(target = "insurePrice", source = "tstItem.insurePrice"),
        Mapping(target = "stndPrice", source = "tstItem.stndPrice"),
        Mapping(target = "crcyCd", source = "tstItem.crcyCd"),
        Mapping(target = "demandCharge", source = "tstItem.demandCharge"),
        Mapping(target = "supval", source = "tstItem.supval"),
        Mapping(target = "addtax", source = "tstItem.addtax"),
        Mapping(target = "demandPriceUpdateYn", source = "tstItem.demandPriceUpdateYn"),
        Mapping(target = "demandPriceUpdateDtime", source = "tstItem.demandPriceUpdateDtime"),
        Mapping(target = "closingCd", source = "tstItem.closingCd"),
        Mapping(target = "closingDtime", source = "tstItem.closingDtime"),
        Mapping(target = "exrtId", source = "tstItem.exrtId"),
        Mapping(target = "closingDemandCharge", source = "tstItem.closingDemandCharge"),
        Mapping(target = "closingSupval", source = "tstItem.closingSupval"),
        Mapping(target = "closingAddtax", source = "tstItem.closingAddtax"),
        Mapping(target = "chargeChangeCd", source = "tstItem.chargeChangeCd"),
        Mapping(target = "closingMemo", source = "tstItem.closingMemo"),
        Mapping(target = "closingUser", source = "tstItem.closingUser"),
        Mapping(target = "creator", source = "tstItem.creator"),
        Mapping(target = "createDtime", source = "tstItem.createDtime"),
        Mapping(target = "updater", source = "tstItem.updater"),
        Mapping(target = "updateDtime", source = "tstItem.updateDtime")
    )
    fun toHstDomain(
        tstItem: TstItem,
        hstCd: String,
        hstMemo: String? = null,
        worker: String,
        workDtime: LocalDateTime
    ): TstItemHst
}
