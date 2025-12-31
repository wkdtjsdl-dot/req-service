package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class PatientInfo(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val patNm: String?,
    val patRrn1: String?,
    val patGenderCd: String?,
    val patBday: LocalDate?,
    val patAge: Int?,
    val patEmail: String?,
    val directAcctCd: String,
    val directAcctBar: String?,
    val custCd: String?,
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
    val spcmCnt: Int?,
    val atchFileGrupId: String?,
    // 테이블공통
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class PatientListInfo(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patNm: String?,
    val patBday: LocalDate?,
    val hospChartNo: String?,
    val tstReqStatCd: String?,
    val directAcctCd: String,
    val directAcctNm: String?,
    val custCd: String,
    val custNm: String?,
    val patAge: Int?,
    val patGenderCd: String?,
    val bzoffiCd: String?,
    val bzoffiNm: String?
)

data class PatientDetail(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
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
    val spcmCnt: Int?,
    val atchFileGrupId: String?,
    // 테이블공통
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)