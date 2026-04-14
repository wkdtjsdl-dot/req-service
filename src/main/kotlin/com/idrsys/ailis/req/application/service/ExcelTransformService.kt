package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.response.TransformResult
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory

/**
 * 엑셀 데이터 변환 서비스
 * col_idx 매핑을 통해 엑셀 행 데이터를 payload JSON으로 변환합니다.
 */
@Service
class ExcelTransformService(
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(ExcelTransformService::class.java)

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
                continue // 빈 값은 스킵
            }

            val fieldName = fieldInfo.ifFieldNm ?: "필드"

            // col_type 분기
            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    val path = fieldInfo.targetPath ?: continue
                    if (path.contains('|')) {
                        // 다중 경로: 정규식 캡처 그룹을 각 path에 분배 (예: patBday|patRrn1)
                        val paths = path.split('|')
                        val groups = extractRegexGroups(cellValue, fieldInfo.ifFieldExps)
                        if (groups.isEmpty()) {
                            errors.add("${fieldName}의 데이터가 잘못되었습니다.")
                        } else {
                            paths.forEachIndexed { i, p ->
                                val groupVal = groups.getOrNull(i)
                                if (!groupVal.isNullOrBlank()) setNestedValue(payload, p, groupVal)
                            }
                        }
                    } else {
                        val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldName)
                        if (validationError != null) errors.add(validationError)
                        // 동일 path에 이미 값이 있으면 줄바꿈으로 이어붙임 (예: memo + 참고사항)
                        val existing = getNestedValue(payload, path)
                        val merged = if (existing != null) "$existing\n$finalValue" else finalValue
                        setNestedValue(payload, path, merged)
                    }
                }
                "CT_REF" -> {
                    val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldName)
                    if (validationError != null) errors.add(validationError)
                    fieldInfo.statDtlCd?.let { refCd ->
                        refItems.add(mapOf("refCd" to refCd, "refCont" to finalValue))
                    }
                }
                "CT_TST" -> {
                    val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldName)
                    if (validationError != null) errors.add(validationError)
                    tstItems.add(mapOf("tstCd" to finalValue))
                }
            }
        }

        if (tstItems.isNotEmpty()) payload["tstItems"] = tstItems
        if (refItems.isNotEmpty()) payload["refItems"] = refItems

        val payloadJson = objectMapper.writeValueAsString(payload)

        // 검증 결과에 따라 procStatCd 결정
        val procStatCd = if (errors.isEmpty()) "VALID_OK" else "VALID_FAIL"
        val errMsg = if (errors.isEmpty()) null else errors.joinToString("; ")

        return TransformResult(payloadJson, procStatCd, errMsg)
    }

    /**
     * 정규식을 사용하여 값을 검증하고 정규화합니다.
     *
     * @param value 검증할 값
     * @param ifFieldExps 정규식 패턴 (null이면 검증 스킵)
     * @param fieldName 필드명 (에러 메시지용)
     * @return Pair(정규화된 값, 에러메시지 또는 null)
     */
    private fun validateAndNormalize(
        value: String,
        ifFieldExps: String?,
        fieldName: String
    ): Pair<String, String?> {
        // 표현식이 없으면 원본 값 그대로 반환
        if (ifFieldExps.isNullOrBlank()) {
            return Pair(value, null)
        }

        val cleanedExps = ifFieldExps.trim()

        // 키-값 매핑 형식: "A→B,C→D" — 값 변환에 사용 (예: M→GD_M,F→GD_F)
        if (cleanedExps.contains('→')) {
            val mappings = cleanedExps.split(',').mapNotNull { entry ->
                val parts = entry.split('→')
                if (parts.size == 2) parts[0].trim() to parts[1].trim() else null
            }.toMap()
            val trimmedValue = value.trim()
            val mapped = mappings[trimmedValue]
            return if (mapped != null) {
                Pair(mapped, null)
            } else {
                Pair(value, "${fieldName}의 값($trimmedValue)이 허용된 값이 아닙니다.")
            }
        }

        // 정규식 패턴
        return try {
            val regex = Regex(cleanedExps)
            val trimmedValue = value.trim()
            val matchResult = regex.find(trimmedValue)

            if (matchResult != null) {
                // 캡처 그룹이 정확히 1개(그룹[1])이고 전체 매칭과 다르면 → 캡처 그룹 값 사용 (정규화 목적)
                // 캡처 그룹이 여러 개면 → 전체 매칭 값 사용 (검증 목적)
                val normalizedValue = if (matchResult.groupValues.size == 2 &&
                    matchResult.groupValues[1] != matchResult.value) {
                    matchResult.groupValues[1]
                } else {
                    matchResult.value
                }
                Pair(normalizedValue, null)
            } else {
                Pair(value, "${fieldName}의 데이터가 잘못되었습니다.")
            }
        } catch (e: Exception) {
            log.warn("정규식 처리 오류 (필드: $fieldName, 패턴: $cleanedExps): ${e.message}")
            Pair(value, "${fieldName}의 데이터 검증 중 오류가 발생했습니다.")
        }
    }

    /**
     * 중첩 경로에 값을 설정합니다.
     * 예: "patient.name" → payload["patient"]["name"] = value
     */
    /**
     * 정규식 캡처 그룹 목록 반환 (그룹 1부터, 전체 매칭 제외)
     */
    private fun extractRegexGroups(value: String, pattern: String?): List<String> {
        if (pattern.isNullOrBlank()) return listOf(value)
        return try {
            val matchResult = Regex(pattern.trim()).find(value.trim()) ?: return emptyList()
            matchResult.groupValues.drop(1).filter { it.isNotEmpty() }
        } catch (e: Exception) {
            log.warn("정규식 캡처 오류 (패턴: $pattern): ${e.message}")
            emptyList()
        }
    }

    /**
     * 중첩 경로에서 값을 읽습니다.
     */
    @Suppress("UNCHECKED_CAST")
    private fun getNestedValue(map: Map<String, Any?>, path: String): Any? {
        val parts = path.split(".")
        var current: Map<String, Any?> = map
        for (i in 0 until parts.size - 1) {
            current = (current[parts[i]] as? Map<String, Any?>) ?: return null
        }
        return current[parts.last()]
    }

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
}