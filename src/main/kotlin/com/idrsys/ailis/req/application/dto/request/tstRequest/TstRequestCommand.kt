package com.idrsys.ailis.req.application.dto.request.tstRequest

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemUpdateCommand
import com.idrsys.ailis.req.application.dto.request.spcm.SpcmUpdateCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemUpdateCommand
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalDateTime

/*
* 접수 검사의뢰 저장 start
*/
data class TstRequestSaveCommand(
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    @field:NotNull
    val tstReqDt: LocalDate,
    @field:NotNull
    val tstReqNo: Long,
    val tstReqPathCd: String? = null,
    @field:NotBlank
    val tstReqDivCd: String,
    @field:NotBlank
    val patNm: String,
    val patRrn1: String? = null,
    val patRrn2: String? = null,
    val patGenderCd: String? = null,
    val patBday: LocalDate? = null,
    val patAge: Int? = null,
    val patEmail: String? = null,
    val directAcctBar: String? = null,
    val hospChartNo: String? = null,
    val memo: String? = null,
    @field:NotBlank
    val reportLanCd: String,
    val remark: String? = null,
    val reqRegYn: Boolean = false,
    val agmtRegYn: Boolean = false,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val spcmTakeDtime: LocalDateTime? = null, // 검체 delete insert 중인데 계속 LocalDateTime으로 받는건지 확인
    val spcmCnt: Int? = null,
    @field:Valid
    val tstItems: List<TstItemSaveCommand>? = null,
    @field:Valid
    val specimens: List<SpcmSaveCommand>? = null,
    @field:Valid
    val refItems: List<RefItemSaveCommand>? = null
)
/*
* 검사항목
*/
data class TstItemSaveCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)
/*
* 검체항목
*/
data class SpcmSaveCommand(
    @field:NotNull
    val spcmNo: Int,
    @field:NotBlank
    val spcmCd: String,
    @field:NotBlank
    val spcmStatCd: String,
    val spcmMemo: String? = null,
    val spcmTakeDtime: LocalDateTime? = null,
    @field:NotNull
    val spcmStrgDtime: LocalDateTime,
    val removeYn: Boolean = false
)
/*
* 참조항목
*/
data class RefItemSaveCommand(
    @field:NotBlank
    val refCd: String,
    @field:NotBlank
    val refCont: String
)
/*
* 접수 검사의뢰 저장 end
*/


/*
* 접수 검사의뢰 확정 start
*/
data class TstRequestConfirmCommand(
    @field:NotNull
    val tstReqDt: LocalDate,
    @field:NotNull
    val tstReqNo: Long,
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    val tstReqPathCd: String? = null,
    @field:NotBlank
    val tstReqDivCd: String,
    @field:NotBlank
    val patNm: String,
    val patRrn1: String? = null,
    val patRrn2: String? = null,
    val patGenderCd: String? = null,
    val patBday: LocalDate? = null,
    val patAge: Int? = null,
    val patEmail: String? = null,
    val directAcctBar: String? = null,
    val hospChartNo: String? = null,
    val memo: String? = null,
    @field:NotBlank
    val reportLanCd: String,
    val remark: String? = null,
    val reqRegYn: Boolean? = null,
    val agmtRegYn: Boolean? = null,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val spcmTakeDtime: LocalDateTime? = null,
    val spcmCnt: Int? = null,
    @field:Valid
    val tstItems: List<TstItemConfirmCommand>,
    @field:Valid
    val specimens: List<SpcmConfirmCommand>? = null,
    @field:Valid
    val refItems: List<RefItemConfirmCommand>? = null
)
/*
* 검사항목
*/
data class TstItemConfirmCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)
/*
* 검체항목
*/
data class SpcmConfirmCommand(
    @field:NotNull
    val spcmNo: Int,
    @field:NotBlank
    val spcmCd: String,
    @field:NotBlank
    val spcmStatCd: String,
    val spcmMemo: String? = null,
    val spcmTakeDtime: LocalDateTime? = null,
    @field:NotNull
    val spcmStrgDtime: LocalDateTime,
    val removeYn: Boolean = false
)
/*
* 참조항목
*/
data class RefItemConfirmCommand(
    @field:NotBlank
    val refCd: String,
    @field:NotBlank
    val refCont: String
)
/*
* 접수 검사의뢰 확정 end
*/
