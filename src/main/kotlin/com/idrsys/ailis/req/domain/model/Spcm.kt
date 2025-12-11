package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.spcm.SpcmUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_spcm")
class Spcm(
    spcmId: String,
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
    @Column("spcm_id")
    val spcmId: String = spcmId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("spcm_no")
    val spcmNo: Int = spcmNo

    @Column("parent_tst_req_spcm_id")
    var parentTstReqSpcmId: String? = parentTstReqSpcmId
        private set

    @Column("spcm_cd")
    var spcmCd: String = spcmCd
        private set

    @Column("spcm_stat_cd")
    var spcmStatCd: String = spcmStatCd
        private set

    @Column("spcm_memo")
    var spcmMemo: String? = spcmMemo
        private set

    @Column("spcm_take_dtime")
    var spcmTakeDtime: LocalDateTime? = spcmTakeDtime
        private set

    @Column("spcm_strg_dtime")
    var spcmStrgDtime: LocalDateTime = spcmStrgDtime
        private set

    @Column("remove_yn")
    var removeYn: Boolean = removeYn
        private set

    @Column("rack_cd")
    var rackCd: String? = rackCd
        private set

    @Column("rack_posit_row")
    var rackPositRow: Int? = rackPositRow
        private set

    @Column("rack_posit_col")
    var rackPositCol: Int? = rackPositCol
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

    override fun getId(): String = spcmId

    override fun isNew(): Boolean = _isNew

    fun update(command: SpcmUpdateCommand, updater: String) {
        this.parentTstReqSpcmId = command.parentTstReqSpcmId
        this.spcmCd = command.spcmCd
        this.spcmStatCd = command.spcmStatCd
        this.spcmMemo = command.spcmMemo
        this.spcmTakeDtime = command.spcmTakeDtime
        this.spcmStrgDtime = command.spcmStrgDtime
        this.removeYn = command.removeYn
        this.rackCd = command.rackCd
        this.rackPositRow = command.rackPositRow
        this.rackPositCol = command.rackPositCol
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
