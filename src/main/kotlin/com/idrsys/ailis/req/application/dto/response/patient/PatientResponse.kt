package com.idrsys.ailis.req.application.dto.response.patient

import com.idrsys.web.excel.ExcelColumn
import java.time.LocalDate
import java.time.LocalDateTime

data class PatientListResponse(
    val patientId: String,
    @ExcelColumn("의뢰일자")
    val tstReqDt: LocalDate,
    @ExcelColumn("의뢰번호")
    val tstReqNo: Long,
    @ExcelColumn("수진자명")
    val patNm: String?,
    @ExcelColumn("차트번호")
    val hospChartNo: String?,
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    @ExcelColumn("병원코드")
    val custCd: String?,
    @ExcelColumn("등록일")
    val createDtime: LocalDateTime
)