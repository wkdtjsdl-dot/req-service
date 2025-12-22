package com.idrsys.ailis.req.application.dto.request.patient

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemRegisterCommand
import com.idrsys.ailis.req.application.dto.request.spcm.SpcmRegisterCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemRegisterCommand
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalDateTime

data class PatientRegisterCommand(
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    @field:NotNull
    val tstReqDt: LocalDate,
    @field:NotNull
    val tstReqNo: Long,
    val tstReqPathCd: String? = null,
    @field:NotBlank
    val tstReqDivCd: String,
    @field:NotBlank
    val patNm: String,
    val patRrn1: String? = null,
    val patRrn2: String? = null,
    val patGenderCd: String? = null,
    val patBday: LocalDate? = null,
    val patAge: Int? = null,
    val patEmail: String? = null,
    val directAcctBar: String? = null,
    val hospChartNo: String? = null,
    val memo: String? = null,
    @field:NotBlank
    val reportLanCd: String,
    val remark: String? = null,
    val reqRegYn: Boolean = false,
    val agmtRegYn: Boolean = false,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val spcmTakeDtime: LocalDateTime? = null,
    val spcmCnt: Int? = null,
    @field:Valid
    val specimens: List<SpcmRegisterCommand>? = null,
    @field:Valid
    val tstItems: List<TstItemRegisterCommand>? = null,
    @field:Valid
    val refItems: List<RefItemRegisterCommand>? = null
)

data class PatientUpdateCommand(
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val patNm: String?,
    val patRrn1: String?,
    val patRrn2: String?,
    val patGenderCd: String?,
    val patBday: LocalDate?,
    val patAge: Int?,
    val patEmail: String?,
    val directAcctCd: String,
    val directAcctBar: String?,
    val custCd: String,
    val hospChartNo: String?,
    val memo: String?,
    val reportLanCd: String,
    val remark: String?,
    val reqRegYn: Boolean,
    val agmtRegYn: Boolean,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val spcmTakeDtime: LocalDateTime?,
    val spcmCnt: Int?
)