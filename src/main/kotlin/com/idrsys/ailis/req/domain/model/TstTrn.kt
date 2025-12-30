package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.tstTrn.TstTrnUpdateCommand
import com.idrsys.common.kor2dbc.generator.UuidGeneratedId
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("tst_scm.rbs_tst_trn")
class TstTrn(
    tstTrnId: String? = null,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstReqStatCd: String,
    patientHstId: String,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) {

    @Id
    @UuidGeneratedId(idFieldName = "tstTrnId")
    @Column("tst_trn_id")
    val tstTrnId: String? = tstTrnId

    @Column("tst_req_dt")
    var tstReqDt: LocalDate = tstReqDt
        private set

    @Column("tst_req_no")
    var tstReqNo: Long = tstReqNo
        private set

    @Column("tst_req_stat_cd")
    var tstReqStatCd: String = tstReqStatCd
        private set

    @Column("patient_hst_id")
    var patientHstId: String = patientHstId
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

    fun update(command: TstTrnUpdateCommand, updater: String) {
        this.tstReqDt = command.tstReqDt
        this.tstReqNo = command.tstReqNo
        this.tstReqStatCd = command.tstReqStatCd
        this.patientHstId = command.patientHstId
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
