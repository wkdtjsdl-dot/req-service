package com.idrsys.ailis.req.application.dto.request.spcm

import java.time.LocalDateTime

data class SpcmUpdateCommand(
    val parentTstReqSpcmId: String?,
    val spcmCd: String,
    val spcmStatCd: String,
    val spcmMemo: String?,
    val spcmTakeDtime: LocalDateTime?,
    val spcmStrgDtime: LocalDateTime,
    val removeYn: Boolean,
    val rackCd: String?,
    val rackPositRow: Int?,
    val rackPositCol: Int?
)
