package com.idrsys.ailis.req.application.dto.query

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Query DTO for unbilled test item with standard charge information
 */
data class UnbilledTstItemWithStndCharge(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val custCd: String,
    val directAcctCd: String,
    val crcyCd: String,
    // 현재 수가
    val currentStndPrice: BigDecimal,
    val currentSupval: BigDecimal,
    val currentAddtax: BigDecimal,
    val currentDemandCharge: BigDecimal,
    // bts_stnd_charge 기준수가 (NULL 가능)
    val stndChargeStndPrice: BigDecimal?,
    val stndChargeSupval: BigDecimal?,
    val stndChargeAddtax: BigDecimal?
)

/**
 * DTO for bulk update of test item charges
 */
data class TstItemChargeUpdate(
    val tstItemId: String,
    val stndPrice: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal,
    val crcyCd: String,
    val demandCharge: BigDecimal
)
