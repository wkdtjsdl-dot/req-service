package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.barcode.BarcodeRequest
import com.idrsys.ailis.req.application.dto.response.BarcodeResponse

interface BarcodeUseCase {
    suspend fun generateBarcodes(request: BarcodeRequest): BarcodeResponse
}
