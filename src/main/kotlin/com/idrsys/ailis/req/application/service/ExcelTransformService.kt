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

            // 정규식 검증 및 정규화
            val (finalValue, validationError) = validateAndNormalize(
                cellValue,
                fieldInfo.ifFieldExps,
                fieldInfo.ifFieldNm ?: "필드"
            )

            if (validationError != null) {
                errors.add(validationError)
                // 검증 실패해도 원본 값을 payload에 포함 (그리드 표시용)
            }

            // col_type 분기 (검증 실패해도 값은 포함)
            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    fieldInfo.targetPath?.let { path ->
                        setNestedValue(payload, path, finalValue)
                    }
                }
                "CT_REF" -> {
                    fieldInfo.statDtlCd?.let { refCd ->
                        refItems.add(mapOf("refCd" to refCd, "refCont" to finalValue))
                    }
                }
                "CT_TST" -> {
                    tstItems.add(mapOf("tstCd" to finalValue, "spcmCd" to ""))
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
        log.info("=== validateAndNormalize 시작 ===")
        log.info("필드명: $fieldName")
        log.info("원본 값: [$value]")
        log.info("원본 값 길이: ${value.length}")
        log.info("원본 값 바이트: ${value.toByteArray().contentToString()}")
        log.info("정규식 패턴: $ifFieldExps")
        log.info("정규식 패턴 길이: ${ifFieldExps?.length}")
        log.info("정규식 패턴 바이트: ${ifFieldExps?.toByteArray()?.contentToString()}")

        // 정규식이 없으면 원본 값 그대로 반환
        if (ifFieldExps.isNullOrBlank()) {
            log.info("정규식 없음 → 원본 값 반환")
            return Pair(value, null)
        }

        return try {
            // 정규식 패턴에서 개행문자 등 제거
            val cleanedPattern = ifFieldExps.trim()

            val regex = Regex(cleanedPattern)
            val trimmedValue = value.trim()
            log.info("trim 후 값: [$trimmedValue]")
            log.info("trim 후 길이: ${trimmedValue.length}")

            // matches vs find 비교
            log.info("regex.matches(trimmedValue): ${regex.matches(trimmedValue)}")
            log.info("regex.containsMatchIn(trimmedValue): ${regex.containsMatchIn(trimmedValue)}")

            val matchResult = regex.find(trimmedValue)
            log.info("정규식 매칭 결과: ${matchResult != null}")

            if (matchResult != null) {
                log.info("매칭된 전체 값: ${matchResult.value}")
                log.info("캡처 그룹 수: ${matchResult.groupValues.size}")
                matchResult.groupValues.forEachIndexed { index, groupValue ->
                    log.info("그룹[$index]: $groupValue")
                }

                // 캡처 그룹이 정확히 1개(그룹[1])이고 전체 매칭과 다르면 → 캡처 그룹 값 사용 (정규화 목적)
                // 캡처 그룹이 여러 개면 → 전체 매칭 값 사용 (검증 목적)
                val normalizedValue = if (matchResult.groupValues.size == 2 &&
                    matchResult.groupValues[1] != matchResult.value) {
                    matchResult.groupValues[1]  // 단일 캡처 그룹: 정규화 목적
                } else {
                    matchResult.value  // 다중 캡처 그룹 또는 캡처 없음: 전체 매칭
                }
                log.info("정규화된 값: $normalizedValue")
                Pair(normalizedValue, null)
            } else {
                log.warn("정규식 매칭 실패! 필드: $fieldName, 값: [$trimmedValue], 패턴: $ifFieldExps")
                Pair(value, "${fieldName}의 데이터가 잘못되었습니다.")
            }
        } catch (e: Exception) {
            log.error("정규식 처리 오류 (필드: $fieldName, 패턴: $ifFieldExps): ${e.message}", e)
            Pair(value, "${fieldName}의 데이터 검증 중 오류가 발생했습니다.")
        }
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
}