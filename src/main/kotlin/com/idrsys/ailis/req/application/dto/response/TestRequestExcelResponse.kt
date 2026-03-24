package com.idrsys.ailis.req.application.dto.response

import com.idrsys.web.excel.ExcelColumn
import java.time.LocalDate
import java.time.LocalDateTime

data class TestRequestExcelResponse(
    @ExcelColumn("단계")
    val tstReqStatCd: String?,
    @ExcelColumn("의뢰일자")
    val tstReqDt: LocalDate,
    @ExcelColumn("의뢰번호")
    val tstReqNo: Long,
    @ExcelColumn("지놈등록번호")
    val genomeRegNo: String?,
    @ExcelColumn("수진자명")
    val patNm: String?,
    @ExcelColumn("직접거래처")
    val directAcctNm: String?,
    @ExcelColumn("재위탁거래처")
    val custNm: String?,
    @ExcelColumn("고객코드")
    val custCd: String,
    @ExcelColumn("생년월일")
    val patBday: LocalDate?,
    @ExcelColumn("차트번호")
    val hospChartNo: String?,
    @ExcelColumn("검사코드")
    val tstCd: String,
    @ExcelColumn("검사명")
    val tstNm: String?,
    @ExcelColumn("검체코드")
    val spcmCd: String?,
    @ExcelColumn("검체명")
    val spcmNm: String? = null,
    @ExcelColumn("등록자")
    val creator: String? = null,
    @ExcelColumn("등록일시")
    val createDtime: LocalDateTime? = null,
)
