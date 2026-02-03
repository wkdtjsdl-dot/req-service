package com.idrsys.ailis.req.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * 엑셀 데이터 변환 서비스
 * col_idx 매핑을 통해 엑셀 행 데이터를 payload JSON으로 변환합니다.
 */
@Service
class ExcelTransformService(
    private val objectMapper: ObjectMapper
) {

    companion object {
        val REQUIRED_FIELDS = setOf("patNm", "custCd")

        // 생년월일 허용 포맷 목록
        val DATE_FORMATS = listOf(
            DateTimeFormatter.ofPattern("yyyyMMdd"),      // 20240101
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),    // 2024-01-01
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),    // 2024/01/01
            DateTimeFormatter.ofPattern("yyyy.MM.dd")     // 2024.01.01
        )

        // 생년월일 관련 필드 경로
        val BIRTH_DATE_FIELDS = setOf("patBirthDt", "birthDt", "birthDate")
    }

    /**
     * 엑셀 행 데이터를 payload JSON으로 변환합니다.
     *
     * @param rowData 엑셀 행 데이터
     * @param fieldInfos 필드 정보 목록
     * @return 변환 결과 (payload JSON, 처리상태, 에러메시지)
     */
    fun transform(
        rowData: ExcelRowData,
        fieldInfos: List<SalesIfFieldInfoResponse>
    ): TransformResult {
        val payload = mutableMapOf<String, Any?>()
        val tstItems = mutableListOf<Map<String, String>>()
        val refItems = mutableListOf<Map<String, String>>()
        val errors = mutableListOf<String>()

        for (fieldInfo in fieldInfos) {
            val colIdx = fieldInfo.colIdx

            // col_idx 유효성 검사
            if (colIdx == null || colIdx < 1) {
                continue  // col_idx 미설정 필드는 스킵
            }

            // 셀 값 조회
            val cellValue = rowData.cells[colIdx]
            if (cellValue.isNullOrBlank()) {
                // 필수 필드인 경우만 에러 처리
                if (fieldInfo.targetPath in REQUIRED_FIELDS) {
                    errors.add("필드 '${fieldInfo.ifFieldNm}': ${colIdx}열 값 없음")
                }
                continue
            }

            // if_field_exps 변환 적용 (M→GD_M,F→GD_FM)
            val transformedValue = applyExpression(cellValue, fieldInfo.ifFieldExps)

            // col_type 분기
            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    fieldInfo.targetPath?.let { path ->
                        // 생년월일 필드인 경우 날짜 변환
                        val finalValue = if (path in BIRTH_DATE_FIELDS) {
                            val parseResult = parseBirthDate(transformedValue)
                            if (parseResult.second != null) {
                                errors.add("필드 '${fieldInfo.ifFieldNm}': ${parseResult.second}")
                                transformedValue  // 파싱 실패 시 원본 값 유지
                            } else {
                                parseResult.first?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: transformedValue
                            }
                        } else {
                            transformedValue
                        }
                        setNestedValue(payload, path, finalValue)
                    }
                }
                "CT_REF" -> {
                    fieldInfo.statDtlCd?.let { refCd ->
                        refItems.add(mapOf("refCd" to refCd, "refCont" to transformedValue))
                    }
                }
                "CT_TST" -> {
                    tstItems.add(mapOf("tstCd" to transformedValue, "spcmCd" to ""))
                }
            }
        }

        if (tstItems.isNotEmpty()) payload["tstItems"] = tstItems
        if (refItems.isNotEmpty()) payload["refItems"] = refItems

        val payloadJson = objectMapper.writeValueAsString(payload)
        val procStatCd = if (errors.isEmpty()) "VALID_OK" else "VALID_FAIL"
        val errMsg = if (errors.isEmpty()) null else errors.joinToString("; ")

        return TransformResult(payloadJson, procStatCd, errMsg)
    }

    /**
     * 값 변환식을 적용합니다.
     * 예: "M→GD_M,F→GD_FM" 형식의 매핑을 파싱하여 변환
     */
    private fun applyExpression(value: String, exps: String?): String {
        if (exps.isNullOrBlank()) return value

        val mappings = exps.split(",").mapNotNull {
            val parts = it.split("→")
            if (parts.size == 2) parts[0].trim() to parts[1].trim() else null
        }.toMap()

        return mappings[value] ?: value
    }

    /**
     * 중첩 경로에 값을 설정합니다.
     * 예: "patient.name" → payload["patient"]["name"] = value
     */
    @Suppress("UNCHECKED_CAST")
    private fun setNestedValue(map: MutableMap<String, Any?>, path: String, value: Any?) {
        val parts = path.split(".")
        var current: MutableMap<String, Any?> = map

        for (i in 0 until parts.size - 1) {
            val part = parts[i]
            current = current.getOrPut(part) { mutableMapOf<String, Any?>() } as MutableMap<String, Any?>
        }

        current[parts.last()] = value
    }

    /**
     * 생년월일 문자열을 파싱합니다.
     * 다양한 포맷을 지원하며, 파싱 성공 시 LocalDate, 실패 시 에러 메시지를 반환합니다.
     *
     * @param value 생년월일 문자열
     * @return Pair(파싱된 날짜 또는 null, 에러메시지 또는 null)
     */
    private fun parseBirthDate(value: String): Pair<LocalDate?, String?> {
        val trimmedValue = value.trim()

        // 빈 값 처리
        if (trimmedValue.isEmpty()) {
            return Pair(null, null)
        }

        // 숫자만 있는 경우 엑셀 날짜 시리얼 넘버일 수 있음 (예: 45292 = 2024-01-01)
        if (trimmedValue.all { it.isDigit() } && trimmedValue.length == 5) {
            return try {
                val serialNumber = trimmedValue.toLong()
                // 엑셀 날짜 시리얼 넘버 변환 (1900-01-01 기준, 엑셀 버그로 +2 보정)
                val date = LocalDate.of(1899, 12, 30).plusDays(serialNumber)
                Pair(date, null)
            } catch (e: Exception) {
                Pair(null, "날짜 형식 오류 (허용: YYYYMMDD, YYYY-MM-DD, YYYY/MM/DD, YYYY.MM.DD)")
            }
        }

        // 다양한 포맷 시도
        for (formatter in DATE_FORMATS) {
            try {
                val date = LocalDate.parse(trimmedValue, formatter)
                return Pair(date, null)
            } catch (e: DateTimeParseException) {
                // 다음 포맷 시도
            }
        }

        return Pair(null, "날짜 형식 오류 (허용: YYYYMMDD, YYYY-MM-DD, YYYY/MM/DD, YYYY.MM.DD)")
    }
}

/**
 * 변환 결과
 * @param payload JSON 문자열
 * @param procStatCd 처리 상태 코드 (VALID_OK / VALID_FAIL)
 * @param errMsg 에러 메시지 (null이면 에러 없음)
 */
data class TransformResult(
    val payload: String,
    val procStatCd: String,
    val errMsg: String?
)
