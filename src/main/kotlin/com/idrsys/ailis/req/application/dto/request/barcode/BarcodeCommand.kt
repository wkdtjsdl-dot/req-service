package com.idrsys.ailis.req.application.dto.request.barcode

data class BarcodePatientRequest(
    val patientId: String,
    val copies: Int = 1
)

data class BarcodeRequest(
    val patients: List<BarcodePatientRequest>,
    val xOffset: Int = 0,
    val yOffset: Int = 0
)
