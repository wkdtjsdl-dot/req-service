package com.idrsys.ailis.req.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.adapter.external.SalesServiceClient
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service

@Service
class ExcelTransformService(
    private val salesServiceClient: SalesServiceClient, // 고객검사코드 → 내부검사코드 조회
    private val spcmCustomRepository: SpcmCustomRepository, // 대표검체 조회
    private val objectMapper: ObjectMapper
) {
    /**
     * 엑셀 row를 의뢰 payload(JSON)로 변환
     */
    suspend fun transformRowToPayload(
        row: Map<String, Any>,
        fieldInfos: List<IfFieldInfoDto>,
        custCd: String
    ): TstRequestPayload {
        val payload = TstRequestPayload(custCd = custCd)
        val refItems = mutableListOf<RefItemPayload>()
        val tstItems = mutableListOf<TstItemPayload>()

        for (fieldInfo in fieldInfos) {
            val excelValue = row[fieldInfo.ifFieldColNm] ?: continue

            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    setDirectField(payload, fieldInfo.targetPath, excelValue, fieldInfo.ifFieldExps)
                }
                "CT_REF" -> {
                    val (keyField, valueField) = parseRefTargetPath(fieldInfo.targetPath)
                    refItems.add(RefItemPayload(
                        refCd = fieldInfo.statDtlCd
                            ?: throw UserDefinedException("REF_CD_MISSING", "stat_dtl_cd 필수"),
                        refCont = excelValue.toString()
                    ))
                }
                "CT_TST" -> {
                    // 1. 고객검사코드 → 내부 검사코드 조회 (sales-service Inner API)
                    val custTstCdResponse = salesServiceClient.getTstCdByCustTstCd(
                        custCd = custCd,
                        custTstCd = excelValue.toString()
                    )

                    val tstCd = custTstCdResponse?.tstCd
                        ?: throw UserDefinedException(
                            "TST_CD_MAPPING_NOT_FOUND",
                            "고객검사코드 매핑 없음: ${excelValue}"
                        )

                    // 2. 내부 검사코드 → 대표검체 조회 (req-service 내부 조회)
                    val spcmCd = spcmCustomRepository.findRepresentativeSpcmCdByTstCd(tstCd)

                    tstItems.add(TstItemPayload(
                        tstCd = tstCd,
                        spcmCd = spcmCd // 대표검체 자동 세팅 (nullable)
                    ))
                }
            }
        }

        payload.refItems = refItems
        payload.tstItems = tstItems
        return payload
    }

    private fun parseRefTargetPath(targetPath: String): Pair<String, String> {
        // "refItems[].refCd:refCont" → ("refCd", "refCont")
        val parts = targetPath.split(".")
        if (parts.size < 2) return Pair("refCd", "refCont")
        val keyValue = parts[1].split(":")
        return Pair(keyValue[0], keyValue.getOrElse(1) { "refCont" })
    }

    private fun setDirectField(
        payload: TstRequestPayload,
        targetPath: String,
        value: Any,
        ifFieldExps: String?
    ) {
        val transformedValue = if (ifFieldExps != null) {
            applyFieldExpression(value.toString(), ifFieldExps)
        } else {
            value.toString()
        }

        when (targetPath) {
            "patNm" -> payload.patNm = transformedValue
            "custCd" -> payload.custCd = transformedValue
            "hospChartNo" -> payload.hospChartNo = transformedValue
            "patGenderCd" -> payload.patGenderCd = transformedValue
            "patRrn1" -> payload.patRrn1 = transformedValue
            "patAge" -> payload.patAge = transformedValue.toIntOrNull()
            "mediSbjtNm" -> payload.mediSbjtNm = transformedValue
            "drNm" -> payload.drNm = transformedValue
            "sikRoom" -> payload.sikRoom = transformedValue
            "memo" -> payload.memo = transformedValue
            "tstReqDt" -> payload.tstReqDt = transformedValue
        }
    }

    private fun applyFieldExpression(value: String, exps: String): String {
        val mapping: Map<String, String> = exps
            .split(",")
            .mapNotNull { token ->
                val t = token.trim()
                if (t.isEmpty()) return@mapNotNull null

                val parts = t.split("→", limit = 2)
                val from = parts[0].trim()
                val to = parts.getOrNull(1)?.trim().takeUnless { it.isNullOrEmpty() } ?: from
                from to to
            }
            .toMap()

        return mapping[value] ?: value
    }

}

// DTO 정의
data class IfFieldInfoDto(
    val ifFieldColNm: String,
    val colType: String,
    val targetPath: String,
    val statDtlCd: String?,
    val ifFieldExps: String?
)

data class TstRequestPayload(
    var custCd: String? = null,
    var patNm: String? = null,
    var hospChartNo: String? = null,
    var patGenderCd: String? = null,
    var patRrn1: String? = null,
    var patAge: Int? = null,
    var mediSbjtNm: String? = null,
    var drNm: String? = null,
    var sikRoom: String? = null,
    var memo: String? = null,
    var tstReqDt: String? = null,
    var refItems: List<RefItemPayload> = emptyList(),
    var tstItems: List<TstItemPayload> = emptyList()
)

data class RefItemPayload(
    val refCd: String,
    val refCont: String
)

data class TstItemPayload(
    val tstCd: String,
    val spcmCd: String? = null
)
