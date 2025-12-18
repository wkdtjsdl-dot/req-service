package com.idrsys.ailis.req.application.dto.request.spcm

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class SpcmRegisterCommand(
    @field:NotNull
    val spcmNo: Int,
    @field:NotBlank
    val spcmCd: String,
    @field:NotBlank
    val spcmStatCd: String,
    val spcmMemo: String? = null,
    val spcmTakeDtime: LocalDateTime? = null,
    @field:NotNull
    val spcmStrgDtime: LocalDateTime,
    val removeYn: Boolean = false,
    val rackCd: String? = null,
    val rackPositRow: Int? = null,
    val rackPositCol: Int? = null
)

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
