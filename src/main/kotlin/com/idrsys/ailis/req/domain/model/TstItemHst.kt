package com.idrsys.ailis.req.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_tst_item_hst")
class TstItemHst(
    tstItemHstId: String,
    hstCd: String,
    hstMemo: String,
    worker: String,
    workDtime: LocalDateTime,
    limsApplyYn: Boolean,
    limsApplyDtime: LocalDateTime?,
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
    @Column("tst_item_hst_id")
    val tstItemHstId: String = tstItemHstId

    @Column("hst_cd")
    val hstCd: String = hstCd

    @Column("hst_memo")
    val hstMemo: String = hstMemo

    @Column("worker")
    val worker: String = worker

    @Column("work_dtime")
    val workDtime: LocalDateTime = workDtime

    @Column("lims_apply_yn")
    val limsApplyYn: Boolean = limsApplyYn

    @Column("lims_apply_dtime")
    val limsApplyDtime: LocalDateTime? = limsApplyDtime

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("tst_req_path_cd")
    val tstReqPathCd: String? = tstReqPathCd

    @Column("tst_req_div_cd")
    val tstReqDivCd: String? = tstReqDivCd

    @Column("tst_req_stat_cd")
    val tstReqStatCd: String? = tstReqStatCd

    @Column("spcm_cd")
    val spcmCd: String? = spcmCd

    @Column("emer_yn")
    val emerYn: Boolean = emerYn

    @Column("retst_num")
    val retstNum: Int = retstNum

    @Column("tst_stat1_cd")
    val tstStat1Cd: String = tstStat1Cd

    @Column("tst_stat2_cd")
    val tstStat2Cd: String = tstStat2Cd

    @Column("tst_rst_type_id")
    val tstRstTypeId: String = tstRstTypeId

    @Column("insure_price")
    val insurePrice: BigDecimal = insurePrice

    @Column("stnd_price")
    val stndPrice: BigDecimal = stndPrice

    @Column("crcy_cd")
    val crcyCd: String = crcyCd

    @Column("special_charge")
    val specialCharge: BigDecimal = specialCharge

    @Column("supval")
    val supval: BigDecimal = supval

    @Column("addtax")
    val addtax: BigDecimal = addtax

    @Column("demand_price_update_yn")
    val demandPriceUpdateYn: Boolean = demandPriceUpdateYn

    @Column("demand_price_update_dtime")
    val demandPriceUpdateDtime: LocalDateTime? = demandPriceUpdateDtime

    @Column("closing_cd")
    val closingCd: String? = closingCd

    @Column("closing_dtime")
    val closingDtime: LocalDateTime? = closingDtime

    @Column("exrt_id")
    val exrtId: Long? = exrtId

    @Column("closing_special_charge")
    val closingSpecialCharge: BigDecimal? = closingSpecialCharge

    @Column("closing_supval")
    val closingSupval: BigDecimal? = closingSupval

    @Column("closing_addtax")
    val closingAddtax: BigDecimal? = closingAddtax

    @Column("charge_change_cd")
    val chargeChangeCd: String? = chargeChangeCd

    @Column("closing_memo")
    val closingMemo: String? = closingMemo

    @Column("closing_user")
    val closingUser: String? = closingUser

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("updat_dtime")
    val updateDtime: LocalDateTime = updateDtime

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    override fun getId(): String = tstItemHstId

    override fun isNew(): Boolean = _isNew
}
