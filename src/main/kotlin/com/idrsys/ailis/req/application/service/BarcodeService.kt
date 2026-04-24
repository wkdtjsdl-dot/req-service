package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.BarcodeItemInfo
import com.idrsys.ailis.req.application.dto.request.barcode.BarcodeRequest
import com.idrsys.ailis.req.application.dto.request.barcode.DailyBarcodeRequest
import com.idrsys.ailis.req.application.dto.response.BarcodeResponse
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.usecase.BarcodeUseCase
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Base64

@Service
@Transactional(readOnly = true)
class BarcodeService(
    private val spcmCustomRepository: SpcmCustomRepository
) : BarcodeUseCase {

    private val koreanFont: Font by lazy {
        BarcodeService::class.java
            .getResourceAsStream("/fonts/NanumGothic.ttf")!!
            .use { Font.createFont(Font.TRUETYPE_FONT, it).deriveFont(26f) }
    }

    override suspend fun generateBarcodes(request: BarcodeRequest): BarcodeResponse {
        val requests = request.patients.map { LocalDate.parse(it.tstReqDt) to it.tstReqNo }
        val copiesMap = request.patients.associate { LocalDate.parse(it.tstReqDt) to it.tstReqNo to it.copies }
        val items = spcmCustomRepository.findBarcodeItemsByPatientRequests(requests)
        val zplAll = items.joinToString("") { item ->
            val copies = copiesMap[item.tstReqDt to item.tstReqNo] ?: 1
            buildZplLabel(item, copies, request.xOffset, request.yOffset)
        }
        val payload = Base64.getEncoder().encodeToString(zplAll.toByteArray(Charsets.UTF_8))
        return BarcodeResponse(payload)
    }

    override suspend fun getDailyBarcodeCount(tstReqDt: String, startTstReqNo: Long?, endTstReqNo: Long?): Long {
        return spcmCustomRepository.countBarcodeItemsByDate(LocalDate.parse(tstReqDt), startTstReqNo, endTstReqNo)
    }

    override suspend fun generateDailyBarcodes(request: DailyBarcodeRequest): BarcodeResponse {
        val items = spcmCustomRepository.findBarcodeItemsByDate(LocalDate.parse(request.tstReqDt), request.startTstReqNo, request.endTstReqNo)
        val zplAll = items.joinToString("") { item ->
            buildZplLabel(item, 1, request.xOffset, request.yOffset)
        }
        val payload = Base64.getEncoder().encodeToString(zplAll.toByteArray(Charsets.UTF_8))
        return BarcodeResponse(payload)
    }

    private fun buildZplLabel(item: BarcodeItemInfo, copies: Int, xOffset: Int, yOffset: Int): String {
        val dayIdx = ChronoUnit.DAYS.between(LocalDate.of(item.tstReqDt.year, 1, 1), item.tstReqDt)
        val dayIdxStr = dayIdx.toString().padStart(4, '0')
        val barcodeValue = "$dayIdxStr${item.tstReqNo}"
        val tstReqNoStr = item.tstReqNo.toString()
        val dateLine = "${item.tstReqDt.format(DateTimeFormatter.BASIC_ISO_DATE)}" +
                "-${tstReqNoStr.dropLast(4)}-${tstReqNoStr.takeLast(4)}"
        val chartNo = item.hospChartNo ?: ""
        val spcmNm = item.spcmNm ?: ""
        val gfHex = buildKoreanGfHex(item.patNm ?: "")

        return buildString {
            appendLine("^XA")
            appendLine("^JUS")
            appendLine("^PW700")
            appendLine("^LL360")
            appendLine("^LH0,0")
            appendLine("^LS0")
            appendLine("^LT0")
            appendLine("^BY2,2,60")

            appendLine("^LH${xOffset},${yOffset}")
            appendLabelFields(this, barcodeValue, chartNo, dateLine, gfHex, spcmNm)

            appendLine("^LH${340 + xOffset},${yOffset}")
            appendLabelFields(this, barcodeValue, chartNo, dateLine, gfHex, spcmNm)

            appendLine("^PQ$copies")
            appendLine("^XZ")
        }
    }

    private fun appendLabelFields(
        sb: StringBuilder,
        barcodeValue: String,
        chartNo: String,
        dateLine: String,
        gfHex: String,
        spcmNm: String
    ) {
        val rowBytes = 20
        val totalBytes = rowBytes * 40
        sb.apply {
            appendLine("^FO15,20")
            appendLine("^BCN,,N,N,N")
            appendLine("^FD$barcodeValue^FS")
            appendLine("^FO115,80")
            appendLine("^A0N,15,12")
            appendLine("^FD$barcodeValue^FS")
            appendLine("^FO15,100")
            appendLine("^A0N,30,25")
            appendLine("^FD$chartNo^FS")
            appendLine("^FO15,135")
            appendLine("^A0N,30,25")
            appendLine("^FD$dateLine^FS")
            appendLine("^FO15,160")
            append("^GFA,$totalBytes,$totalBytes,$rowBytes,$gfHex")
            appendLine("^FS")
            if (spcmNm.isNotBlank()) {
                appendLine("^FO200,170")
                appendLine("^A0N,25,21")
                appendLine("^FD${spcmNm.take(11)}^FS")
            }
        }
    }

    private fun buildKoreanGfHex(text: String): String {
        val width = 160
        val height = 40
        val img = BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF)
        g.color = Color.WHITE
        g.fillRect(0, 0, width, height)
        g.color = Color.BLACK
        g.font = koreanFont
        g.drawString(text, 2, 32)
        g.dispose()

        val rowBytes = (width + 7) / 8  // 20
        val raster = img.raster

        // 각 row를 raw hex로 생성
        val rows = Array(height) { y ->
            buildString {
                for (b in 0 until rowBytes) {
                    var byte = 0
                    for (bit in 0 until 8) {
                        val x = b * 8 + bit
                        if (x < width && raster.getSample(x, y, 0) == 0)
                            byte = byte or (0x80 ushr bit)
                    }
                    append(byte.toString(16).padStart(2, '0').uppercase())
                }
            }
        }

        // ZPL 압축: RLE + ':' (이전 row 반복)
        val sb = StringBuilder()
        var prevRow = ""
        for (row in rows) {
            if (row == prevRow) {
                sb.append(':')
            } else {
                sb.append(zplRleEncodeRow(row))
                prevRow = row
            }
        }
        return sb.toString()
    }

    private fun zplRleEncodeRow(row: String): String {
        if (row.isEmpty()) return row
        val sb = StringBuilder()
        var i = 0
        while (i < row.length) {
            val c = row[i]
            var count = 1
            while (i + count < row.length && row[i + count] == c) count++
            if (count == 1) {
                sb.append(c)
            } else {
                var remaining = count
                while (remaining > 0) {
                    val n = minOf(remaining, 40)
                    val letter = if (n <= 20) 'G' + (n - 1) else 'g' + (n - 21)
                    sb.append(letter.toChar())
                    sb.append(c)
                    remaining -= n
                }
            }
            i += count
        }
        return sb.toString()
    }
}
