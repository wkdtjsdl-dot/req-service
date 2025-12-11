package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.doc.DocUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_doc")
class Doc(
    docId: String,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    atchGrupId: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("doc_id")
    val docId: String = docId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("atch_grup_id")
    var atchGrupId: String = atchGrupId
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

    override fun getId(): String = docId

    override fun isNew(): Boolean = _isNew

    fun update(command: DocUpdateCommand, updater: String) {
        this.atchGrupId = command.atchGrupId
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
