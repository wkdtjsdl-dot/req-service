package com.idrsys.ailis.req.application.dto.query

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class AmtChgInfo(
    val amtChgId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val beforeChangePrice: BigDecimal?,
    val afterChangePrice: BigDecimal?,
    val priceChangeCd: String?,
    val tstItemSetYn: Boolean?,
    val apprInfoId: String?,
    val apprSubmsEmpNo: String?,
    val apprSubmsDtime: LocalDateTime?,
    val currApprSeq: Int?,
    val lastApprStatCd: String?,
    val apprLvlCd: String?,
    val oldTstReqDt: LocalDate?,
    val oldTstReqNo: Long?,
    val remark: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
