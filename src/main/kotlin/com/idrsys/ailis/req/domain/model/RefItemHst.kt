package com.idrsys.ailis.req.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_ref_item_hst")
class RefItemHst(
    refItemHstId: String,
    hstCd: String,
    hstMemo: String,
    worker: String,
    workDtime: LocalDateTime,
    limsApplyYn: Boolean,
    limsApplyDtime: LocalDateTime?,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    refItemCd: String,
    refCont: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("ref_item_hst_id")
    val refItemHstId: String = refItemHstId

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

    @Column("ref_item_cd")
    val refItemCd: String = refItemCd

    @Column("ref_cont")
    val refCont: String = refCont

    @Column("creator")
    val creator: String = creator

    @Column("create_dtime")
    val createDtime: LocalDateTime = createDtime

    @Column("updater")
    val updater: String = updater

    @Column("update_dtime")
    val updateDtime: LocalDateTime = updateDtime

    @Transient
    private var _isNew: Boolean = false

    fun setAsNew() {
        this._isNew = true
    }

    override fun getId(): String = refItemHstId

    override fun isNew(): Boolean = _isNew
}
