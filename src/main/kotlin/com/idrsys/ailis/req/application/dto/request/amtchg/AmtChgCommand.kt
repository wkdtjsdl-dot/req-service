package com.idrsys.ailis.req.application.dto.request.amtChg

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class AmtChgUpdateCommand(
    val beforeChangePrice: BigDecimal?,
    val afterChangePrice: BigDecimal?,
    val priceChangeCd: String?,
    val tstItemSetYn: Boolean?,
    val apprInfoNo: Long?,
    val apprSubmsEmpNo: String?,
    val apprSubmsDtime: LocalDateTime?,
    val currApprSeq: Int?,
    val lastApprStatCd: String?,
    val apprLvlCd: String?,
    val oldTstReqDt: LocalDate?,
    val oldTstReqNo: Long?,
    val remark: String?
)

data class AmtChgApproveRequest(
    val amtChgId: String,
    val apprMemo: String? = null
)
