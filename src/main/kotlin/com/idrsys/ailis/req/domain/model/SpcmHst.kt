package com.idrsys.ailis.req.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_spcm_hst")
class SpcmHst(
    spcmHstId: String,
    hstCd: String,
    hstMemo: String,
    worker: String,
    workDtime: LocalDateTime,
    limsApplyYn: Boolean,
    limsApplyDtime: LocalDateTime?,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    spcmNo: Int,
    parentTstReqSpcmId: String?,
    spcmCd: String,
    spcmStatCd: String,
    spcmMemo: String?,
    spcmTakeDtime: LocalDateTime?,
    spcmStrgDtime: LocalDateTime,
    removeYn: Boolean,
    rackCd: String?,
    rackPositRow: Int?,
    rackPositCol: Int?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("spcm_hst_id")
    val spcmHstId: String = spcmHstId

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

    @Column("spcm_no")
    val spcmNo: Int = spcmNo

    @Column("parent_tst_req_spcm_id")
    val parentTstReqSpcmId: String? = parentTstReqSpcmId

    @Column("spcm_cd")
    val spcmCd: String = spcmCd

    @Column("spcm_stat_cd")
    val spcmStatCd: String = spcmStatCd

    @Column("spcm_memo")
    val spcmMemo: String? = spcmMemo

    @Column("spcm_take_dtime")
    val spcmTakeDtime: LocalDateTime? = spcmTakeDtime

    @Column("spcm_strg_dtime")
    val spcmStrgDtime: LocalDateTime = spcmStrgDtime

    @Column("remove_yn")
    val removeYn: Boolean = removeYn

    @Column("rack_cd")
    val rackCd: String? = rackCd

    @Column("rack_posit_row")
    val rackPositRow: Int? = rackPositRow

    @Column("rack_posit_col")
    val rackPositCol: Int? = rackPositCol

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

    override fun getId(): String = spcmHstId

    override fun isNew(): Boolean = _isNew
}
