package com.idrsys.ailis.req.application.dto.request.patient

data class PatientSearchParam(
    val startDt: String? = null,
    val endDt: String? = null,
    val patNm: String? = null,
    val hospChartNo: String? = null
)
