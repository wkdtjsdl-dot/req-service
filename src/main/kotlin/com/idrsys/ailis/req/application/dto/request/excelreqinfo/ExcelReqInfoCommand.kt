package com.idrsys.ailis.req.application.dto.request.excelReqInfo

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 엑셀 의뢰 등록 Command
 * - 프론트엔드에서 받는 payload를 기반으로 TstRequestSaveCommand를 생성하기 위한 DTO
 */
data class ExcelReqInfoRegisterCommand(
    @field:NotBlank
    val excelInfoId: String,
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    @field:NotBlank
    val patNm: String,
    val hospChartNo: String? = null,
    val patGenderCd: String? = null,
    val patRrn1: String? = null,
    val patAge: Int? = null,
    val patBday: LocalDate? = null,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val memo: String? = null,
    val spcmTakeDtime: LocalDateTime? = null,
    @field:NotBlank
    val tstReqDivCd: String = "RQDV_NR",  // 의뢰구분 (기본값: 일반의뢰)
    @field:NotBlank
    val reportLanCd: String = "LG_KO",    // 결과지 언어 (기본값: 한국어)
    @field:Valid
    @field:NotNull
    val tstItems: List<TstItemRegisterCommand>,
    @field:Valid
    val refItems: List<RefItemRegisterCommand>? = null
)

/**
 * 검사항목 등록 Command
 */
data class TstItemRegisterCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)

/**
 * 참조항목 등록 Command
 */
data class RefItemRegisterCommand(
    @field:NotBlank
    val refCd: String,
    @field:NotBlank
    val refCont: String
)

data class ExcelReqInfoUpdateCommand(
    val uploadFileInfoId: String,
    val reqCreateYn: Boolean,
    val reqCreateDtime: LocalDateTime?,
    val reqCreatorId: String?,
    val tstReqDt: LocalDate,
    val tstReqNo: String,
    val custCd: String,
    val directAcctCd: String,
    val mediSbjtCd: String,
    val mediSbjtNm: String,
    val patNm: String,
    val patAge: Int,
    val patGenderCd: String,
    val patRrn1: String,
    val patRrn2: String?,
    val patRrn3: String?,
    val patRrn4: String,
    val patRrn5: String,
    val hospChartNo: String,
    val sikRoom: String,
    val drNm: String,
    val memo: String,
    val spcmTakeDtime: LocalDateTime?,
    val tstCd: String?,
    val spcmCd: String,
    val custTstCd: String,
    val custTstNm: String,
    val etcData1: String,
    val etcData2: String,
    val etcData3: String,
    val etcData4: String,
    val etcData5: String,
    val regDivCd: String,
    val hospBarcodeNo: String,
    val ifSeq: Long?
)