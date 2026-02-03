package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.UnbilledTstItemWithStndCharge
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate

internal fun Row.toUnbilledTstItemWithStndCharge(): UnbilledTstItemWithStndCharge {
    return UnbilledTstItemWithStndCharge(
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", java.lang.Long::class.java)!!.toLong(),
        tstCd = this.get("tst_cd", String::class.java)!!,
        custCd = this.get("cust_cd", String::class.java)!!,
        directAcctCd = this.get("direct_acct_cd", String::class.java) ?: "",
        crcyCd = this.get("crcy_cd", String::class.java) ?: "",
        currentStndPrice = this.get("current_stnd_price", BigDecimal::class.java) ?: BigDecimal.ZERO,
        currentSupval = this.get("current_supval", BigDecimal::class.java) ?: BigDecimal.ZERO,
        currentAddtax = this.get("current_addtax", BigDecimal::class.java) ?: BigDecimal.ZERO,
        currentDemandCharge = this.get("current_demand_charge", BigDecimal::class.java) ?: BigDecimal.ZERO,
        stndChargeStndPrice = this.get("stnd_charge_stnd_price", BigDecimal::class.java),
        stndChargeSupval = this.get("stnd_charge_supval", BigDecimal::class.java),
        stndChargeAddtax = this.get("stnd_charge_addtax", BigDecimal::class.java)
    )
}
