package com.idrsys.ailis.req.application.dto.request.labsClosing

import java.time.LocalDate

data class LabsClosingSearchParam(
    val startDt: LocalDate,
    val endDt: LocalDate,
    val custCd: String? = null,
    val tstReqDt: LocalDate? = null,
)
