package com.idrsys.ailis.req.application.dto.query

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class TstItemInfo(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String,          // bts_item.tst_nm
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val spcmCd: String?,
    val emerYn: Boolean,
    val retstNum: Int,
    val tstStat1Cd: String,
    val tstStat2Cd: String,
    val tstRstTypeId: String,
    val insurePrice: BigDecimal,
    val stndPrice: BigDecimal,
    val crcyCd: String,
    val demandCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal,
    val demandPriceUpdateYn: Boolean,
    val demandPriceUpdateDtime: LocalDateTime?,
    val closingCd: String?,
    val closingDtime: LocalDateTime?,
    val exrtId: Long?,
    val closingDemandCharge: BigDecimal?,
    val closingSupval: BigDecimal?,
    val closingAddtax: BigDecimal?,
    val chargeChangeCd: String?,
    val closingMemo: String?,
    val closingUser: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class TstItemDeleteInfo(
    val tstCd: String,
    val spcmCd: String
)

/**
 * Internal DTO for StandardCharge data from BTS_STND_CHARGE.
 * TstItemCustomRepositoryImpl에서 수가 정보 select - insert 할 때 사용.
 */
internal data class StandardChargeInfo(
    val tstCd: String,
    val stndPrice: BigDecimal,
    val insurePrice: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal
)