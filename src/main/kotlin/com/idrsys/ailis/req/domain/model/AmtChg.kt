package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_amt_chg")
class AmtChg(
    amtChgId: String,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstCd: String,
    beforeChangePrice: BigDecimal?,
    afterChangePrice: BigDecimal?,
    priceChangeCd: String?,
    tstItemSetYn: Boolean?,
    apprInfoId: String?,
    apprSubmsEmpNo: String?,
    apprSubmsDtime: LocalDateTime?,
    currApprSeq: Int?,
    lastApprStatCd: String?,
    apprLvlCd: String?,
    oldTstReqDt: LocalDate?,
    oldTstReqNo: Long?,
    remark: String?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("amt_chg_id")
    val amtChgId: String = amtChgId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_cd")
    val tstCd: String = tstCd

    @Column("before_change_price")
    var beforeChangePrice: BigDecimal? = beforeChangePrice
        private set

    @Column("after_change_price")
    var afterChangePrice: BigDecimal? = afterChangePrice
        private set

    @Column("price_change_cd")
    var priceChangeCd: String? = priceChangeCd
        private set

    @Column("tst_item_set_yn")
    var tstItemSetYn: Boolean? = tstItemSetYn
        private set

    @Column("appr_info_id")
    var apprInfoId: String? = apprInfoId
        private set

    @Column("appr_subms_emp_no")
    var apprSubmsEmpNo: String? = apprSubmsEmpNo
        private set

    @Column("appr_subms_dtime")
    var apprSubmsDtime: LocalDateTime? = apprSubmsDtime
        private set

    @Column("curr_appr_seq")
    var currApprSeq: Int? = currApprSeq
        private set

    @Column("last_appr_stat_cd")
    var lastApprStatCd: String? = lastApprStatCd
        private set

    @Column("appr_lvl_cd")
    var apprLvlCd: String? = apprLvlCd
        private set

    @Column("old_tst_req_dt")
    var oldTstReqDt: LocalDate? = oldTstReqDt
        private set

    @Column("old_tst_req_no")
    var oldTstReqNo: Long? = oldTstReqNo
        private set

    @Column("remark")
    var remark: String? = remark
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

    @Column("update_dtime")
    var updateDtime: LocalDateTime = updateDtime
        private set

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    override fun getId(): String = amtChgId

    override fun isNew(): Boolean = _isNew

    fun update(command: AmtChgUpdateCommand, updater: String) {
        this.beforeChangePrice = command.beforeChangePrice
        this.afterChangePrice = command.afterChangePrice
        this.priceChangeCd = command.priceChangeCd
        this.tstItemSetYn = command.tstItemSetYn
        this.apprInfoId = command.apprInfoId
        this.apprSubmsEmpNo = command.apprSubmsEmpNo
        this.apprSubmsDtime = command.apprSubmsDtime
        this.currApprSeq = command.currApprSeq
        this.lastApprStatCd = command.lastApprStatCd
        this.apprLvlCd = command.apprLvlCd
        this.oldTstReqDt = command.oldTstReqDt
        this.oldTstReqNo = command.oldTstReqNo
        this.remark = command.remark
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
