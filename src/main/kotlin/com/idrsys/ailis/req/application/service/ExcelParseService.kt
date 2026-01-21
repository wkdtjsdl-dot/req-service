package com.idrsys.ailis.req.application.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.springframework.stereotype.Service
import java.io.ByteArrayInputStream

/**
 * 엑셀 파싱 서비스
 * Apache POI를 사용하여 엑셀 파일을 파싱합니다.
 */
@Service
class ExcelParseService {

    /**
     * 엑셀 파일을 파싱하여 행 데이터 목록을 반환합니다.
     *
     * @param fileBytes 엑셀 파일 바이트 배열
     * @param fileExt 파일 확장자 (xlsx, xls)
     * @param headerInclYn 헤더 포함 여부 (true면 첫 행 스킵)
     * @param skipRowCnt 추가로 건너뛸 행 수
     * @return 파싱된 행 데이터 목록
     */
    suspend fun parseExcel(
        fileBytes: ByteArray,
        fileExt: String,
        headerInclYn: Boolean,
        skipRowCnt: Int
    ): List<ExcelRowData> = withContext(Dispatchers.IO) {
        val effectiveSkip = (if (headerInclYn) 1 else 0) + skipRowCnt

        val workbook = WorkbookFactory.create(ByteArrayInputStream(fileBytes))
        val sheet = workbook.getSheetAt(0)

        val formatter = DataFormatter()
        val evaluator = workbook.creationHelper.createFormulaEvaluator()

        val result = mutableListOf<ExcelRowData>()

        for (rowIdx in effectiveSkip..sheet.lastRowNum) {
            val row = sheet.getRow(rowIdx) ?: continue
            val cells = mutableMapOf<Int, String>()

            val lastCellNum = row.lastCellNum.toInt()
            for (cellIdx in 0 until lastCellNum) {
                val cell = row.getCell(cellIdx) ?: continue
                val colIdx = cellIdx + 1  // 1-based index
                cells[colIdx] = formatter.formatCellValue(cell, evaluator)
            }

            // 빈 행이 아닌 경우에만 추가
            if (cells.values.any { it.isNotBlank() }) {
                result.add(ExcelRowData(rowNo = rowIdx + 1, cells = cells))
            }
        }

        workbook.close()
        result
    }
}

/**
 * 엑셀 행 데이터
 * @param rowNo 행 번호 (1-based)
 * @param cells 컬럼 인덱스(1-based) → 셀 값 맵
 */
data class ExcelRowData(
    val rowNo: Int,
    val cells: Map<Int, String>
)
