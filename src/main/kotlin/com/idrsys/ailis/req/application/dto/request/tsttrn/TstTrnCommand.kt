package com.idrsys.ailis.req.application.dto.request.tstTrn

import java.time.LocalDate

data class TstTrnUpdateCommand(
    val tstReqDt: LocalDate,
    val tstReqNo: String,
    val tstReqStatCd: String,
    val patientHstId: String
)