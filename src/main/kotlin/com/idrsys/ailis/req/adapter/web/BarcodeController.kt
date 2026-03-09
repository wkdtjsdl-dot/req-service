package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.barcode.BarcodeRequest
import com.idrsys.ailis.req.application.dto.response.BarcodeResponse
import com.idrsys.ailis.req.application.usecase.BarcodeUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/barcodes")
@Tag(name = "BarcodeController", description = "바코드 인쇄 Controller")
class BarcodeController(private val barcodeUseCase: BarcodeUseCase) {

    @PostMapping
    @Operation(summary = "generateBarcodes", description = "바코드 ZPL 생성 (base64)")
    suspend fun generateBarcodes(
        @RequestBody request: BarcodeRequest
    ): BarcodeResponse = barcodeUseCase.generateBarcodes(request)
}
