package com.idrsys.ailis.req.application.dto.request.excelreqinfo

import java.time.LocalDate
import java.time.LocalDateTime

data class ExcelReqInfoUpdateCommand(
    val uploadFileInfoId: String,
    val ifId: String,
    val reqCreateYn: Boolean,
    val reqCreateDtime: LocalDateTime?,
    val reqCreatorId: String?,
    val tstReqDt: LocalDate,
    val tstReqNo: String,
    val custCd: String,
    val directAcctCd: String,
    val mediSbjtCd: String,
    val mediSbjtNm: String,
    val patNm: String,
    val patAge: Int,
    val patGenderCd: String,
    val patRrn1: String,
    val patRrn2: String?,
    val patRrn3: String?,
    val patRrn4: String,
    val patRrn5: String,
    val hospChartNo: String,
    val sikRoom: String,
    val drNm: String,
    val memo: String,
    val spcmTakeDtime: LocalDateTime?,
    val tstCd: String?,
    val spcmCd: String,
    val custTstCd: String,
    val custTstNm: String,
    val etcData1: String,
    val etcData2: String,
    val etcData3: String,
    val etcData4: String,
    val etcData5: String,
    val regDivCd: String,
    val hospBarcodeNo: String,
    val ifSeq: Long?
)