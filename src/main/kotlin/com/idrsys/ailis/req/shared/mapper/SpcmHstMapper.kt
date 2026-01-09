package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.SpcmInfo
import com.idrsys.ailis.req.domain.model.SpcmHst
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface SpcmHstMapper {
    @Mappings(
        Mapping(target = "spcmHstId", ignore = true),
        Mapping(target = "hstCd", source = "hstCd"),
        Mapping(target = "hstMemo", source = "hstMemo"),
        Mapping(target = "worker", source = "worker"),
        Mapping(target = "workDtime", source = "workDtime"),
        Mapping(target = "limsApplyYn", constant = "false"),
        Mapping(target = "limsApplyDtime", ignore = true),
        Mapping(target = "tstReqDt", source = "spcmInfo.tstReqDt"),
        Mapping(target = "tstReqNo", source = "spcmInfo.tstReqNo"),
        Mapping(target = "spcmNo", source = "spcmInfo.spcmNo"),
        Mapping(target = "parentTstReqSpcmId", source = "spcmInfo.parentTstReqSpcmId"),
        Mapping(target = "spcmCd", source = "spcmInfo.spcmCd"),
        Mapping(target = "spcmStatCd", source = "spcmInfo.spcmStatCd"),
        Mapping(target = "spcmMemo", source = "spcmInfo.spcmMemo"),
        Mapping(target = "spcmTakeDtime", source = "spcmInfo.spcmTakeDtime"),
        Mapping(target = "spcmStrgDtime", source = "spcmInfo.spcmStrgDtime"),
        Mapping(target = "removeYn", source = "spcmInfo.removeYn"),
        Mapping(target = "rackCd", source = "spcmInfo.rackCd"),
        Mapping(target = "rackPositRow", source = "spcmInfo.rackPositRow"),
        Mapping(target = "rackPositCol", source = "spcmInfo.rackPositCol"),
        Mapping(target = "creator", source = "spcmInfo.creator"),
        Mapping(target = "createDtime", source = "spcmInfo.createDtime"),
        Mapping(target = "updater", source = "spcmInfo.updater"),
        Mapping(target = "updateDtime", source = "spcmInfo.updateDtime")
    )
    fun toHstDomainFromInfo(
        spcmInfo: SpcmInfo,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        workDtime: LocalDateTime
    ): SpcmHst
}
