package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.tstitem.TstItemUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_tst_item")
class TstItem(
    tstItemId: String,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    tstReqPathCd: String?,
    tstReqDivCd: String?,
    tstReqStatCd: String?,
    spcmCd: String?,
    emerYn: Boolean,
    retstNum: Int,
    tstStat1Cd: String,
    tstStat2Cd: String,
    tstRstTypeId: String,
    insurePrice: BigDecimal,
    stndPrice: BigDecimal,
    crcyCd: String,
    specialCharge: BigDecimal,
    supval: BigDecimal,
    addtax: BigDecimal,
    demandPriceUpdateYn: Boolean,
    demandPriceUpdateDtime: LocalDateTime?,
    closingCd: String?,
    closingDtime: LocalDateTime?,
    exrtId: Long?,
    closingSpecialCharge: BigDecimal?,
    closingSupval: BigDecimal?,
    closingAddtax: BigDecimal?,
    chargeChangeCd: String?,
    closingMemo: String?,
    closingUser: String?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("tst_item_id")
    val tstItemId: String = tstItemId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("tst_req_path_cd")
    var tstReqPathCd: String? = tstReqPathCd
        private set

    @Column("tst_req_div_cd")
    var tstReqDivCd: String? = tstReqDivCd
        private set

    @Column("tst_req_stat_cd")
    var tstReqStatCd: String? = tstReqStatCd
        private set

    @Column("spcm_cd")
    var spcmCd: String? = spcmCd
        private set

    @Column("emer_yn")
    var emerYn: Boolean = emerYn
        private set

    @Column("retst_num")
    var retstNum: Int = retstNum
        private set

    @Column("tst_stat1_cd")
    var tstStat1Cd: String = tstStat1Cd
        private set

    @Column("tst_stat2_cd")
    var tstStat2Cd: String = tstStat2Cd
        private set

    @Column("tst_rst_type_id")
    var tstRstTypeId: String = tstRstTypeId
        private set

    @Column("insure_price")
    var insurePrice: BigDecimal = insurePrice
        private set

    @Column("stnd_price")
    var stndPrice: BigDecimal = stndPrice
        private set

    @Column("crcy_cd")
    var crcyCd: String = crcyCd
        private set

    @Column("special_charge")
    var specialCharge: BigDecimal = specialCharge
        private set

    @Column("supval")
    var supval: BigDecimal = supval
        private set

    @Column("addtax")
    var addtax: BigDecimal = addtax
        private set

    @Column("demand_price_update_yn")
    var demandPriceUpdateYn: Boolean = demandPriceUpdateYn
        private set

    @Column("demand_price_update_dtime")
    var demandPriceUpdateDtime: LocalDateTime? = demandPriceUpdateDtime
        private set

    @Column("closing_cd")
    var closingCd: String? = closingCd
        private set

    @Column("closing_dtime")
    var closingDtime: LocalDateTime? = closingDtime
        private set

    @Column("exrt_id")
    var exrtId: Long? = exrtId
        private set

    @Column("closing_special_charge")
    var closingSpecialCharge: BigDecimal? = closingSpecialCharge
        private set

    @Column("closing_supval")
    var closingSupval: BigDecimal? = closingSupval
        private set

    @Column("closing_addtax")
    var closingAddtax: BigDecimal? = closingAddtax
        private set

    @Column("charge_change_cd")
    var chargeChangeCd: String? = chargeChangeCd
        private set

    @Column("closing_memo")
    var closingMemo: String? = closingMemo
        private set

    @Column("closing_user")
    var closingUser: String? = closingUser
        private set

    @Column("creator")
    var creator: String = creator
        private set

    @Column("create_dtime")
    var createDtime: LocalDateTime = createDtime
        private set

    @Column("updater")
    var updater: String = updater
        private set

    @Column("updat_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    override fun getId(): String = tstItemId

    override fun isNew(): Boolean = _isNew

    fun update(command: TstItemUpdateCommand, updater: String) {
        this.tstReqPathCd = command.tstReqPathCd
        this.tstReqDivCd = command.tstReqDivCd
        this.tstReqStatCd = command.tstReqStatCd
        this.spcmCd = command.spcmCd
        this.emerYn = command.emerYn
        this.retstNum = command.retstNum
        this.tstStat1Cd = command.tstStat1Cd
        this.tstStat2Cd = command.tstStat2Cd
        this.tstRstTypeId = command.tstRstTypeId
        this.insurePrice = command.insurePrice
        this.stndPrice = command.stndPrice
        this.crcyCd = command.crcyCd
        this.specialCharge = command.specialCharge
        this.supval = command.supval
        this.addtax = command.addtax
        this.demandPriceUpdateYn = command.demandPriceUpdateYn
        this.demandPriceUpdateDtime = command.demandPriceUpdateDtime
        this.closingCd = command.closingCd
        this.closingDtime = command.closingDtime
        this.exrtId = command.exrtId
        this.closingSpecialCharge = command.closingSpecialCharge
        this.closingSupval = command.closingSupval
        this.closingAddtax = command.closingAddtax
        this.chargeChangeCd = command.chargeChangeCd
        this.closingMemo = command.closingMemo
        this.closingUser = command.closingUser
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
