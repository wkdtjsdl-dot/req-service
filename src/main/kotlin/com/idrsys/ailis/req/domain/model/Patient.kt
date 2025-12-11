package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_patient")
class Patient(
    patientId: String,
    tstReqDt: LocalDate,
    tstReqNo: Long,
    tstReqPathCd: String?,
    tstReqDivCd: String?,
    tstReqStatCd: String?,
    patNm: String?,
    patRrn1: String?,
    patRrn2: String?,
    patGenderCd: String?,
    patBday: LocalDate?,
    patAge: Int?,
    patEmail: String?,
    directAcctCd: String,
    directAcctBar: String?,
    custCd: String?,
    hospChartNo: String?,
    memo: String?,
    reportLanCd: String,
    remark: String?,
    reqRegYn: Boolean,
    agmtRegYn: Boolean,
    mediSbjtNm: String?,
    drNm: String?,
    sikRoom: String?,
    spcmTakeDtime: LocalDateTime?,
    spcmCnt: Int?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("patient_id")
    val patientId: String = patientId

    @Column("tst_req_dt")
    val tstReqDt: LocalDate = tstReqDt

    @Column("tst_req_no")
    val tstReqNo: Long = tstReqNo

    @Column("tst_req_path_cd")
    var tstReqPathCd: String? = tstReqPathCd
        private set

    @Column("tst_req_div_cd")
    var tstReqDivCd: String? = tstReqDivCd
        private set

    @Column("tst_req_stat_cd")
    var tstReqStatCd: String? = tstReqStatCd
        private set

    @Column("pat_nm")
    var patNm: String? = patNm
        private set

    @Column("pat_rrn1")
    var patRrn1: String? = patRrn1
        private set

    @Column("pat_rrn2")
    var patRrn2: String? = patRrn2
        private set

    @Column("pat_gender_cd")
    var patGenderCd: String? = patGenderCd
        private set

    @Column("pat_bday")
    var patBday: LocalDate? = patBday
        private set

    @Column("pat_age")
    var patAge: Int? = patAge
        private set

    @Column("pat_email")
    var patEmail: String? = patEmail
        private set

    @Column("direct_acct_cd")
    var directAcctCd: String = directAcctCd
        private set

    @Column("direct_acct_bar")
    var directAcctBar: String? = directAcctBar
        private set

    @Column("cust_cd")
    var custCd: String? = custCd
        private set

    @Column("hosp_chart_no")
    var hospChartNo: String? = hospChartNo
        private set

    @Column("memo")
    var memo: String? = memo
        private set

    @Column("report_lan_cd")
    var reportLanCd: String = reportLanCd
        private set

    @Column("remark")
    var remark: String? = remark
        private set

    @Column("req_reg_yn")
    var reqRegYn: Boolean = reqRegYn
        private set

    @Column("agmt_reg_yn")
    var agmtRegYn: Boolean = agmtRegYn
        private set

    @Column("medi_sbjt_nm")
    var mediSbjtNm: String? = mediSbjtNm
        private set

    @Column("dr_nm")
    var drNm: String? = drNm
        private set

    @Column("sik_room")
    var sikRoom: String? = sikRoom
        private set

    @Column("spcm_take_dtime")
    var spcmTakeDtime: LocalDateTime? = spcmTakeDtime
        private set

    @Column("spcm_cnt")
    var spcmCnt: Int? = spcmCnt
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

    override fun getId(): String = patientId

    override fun isNew(): Boolean = _isNew

    fun update(command: PatientUpdateCommand, updater: String) {
        this.tstReqPathCd = command.tstReqPathCd
        this.tstReqDivCd = command.tstReqDivCd
        this.tstReqStatCd = command.tstReqStatCd
        this.patNm = command.patNm
        this.patRrn1 = command.patRrn1
        this.patRrn2 = command.patRrn2
        this.patGenderCd = command.patGenderCd
        this.patBday = command.patBday
        this.patAge = command.patAge
        this.patEmail = command.patEmail
        this.directAcctCd = command.directAcctCd
        this.directAcctBar = command.directAcctBar
        this.custCd = command.custCd
        this.hospChartNo = command.hospChartNo
        this.memo = command.memo
        this.reportLanCd = command.reportLanCd
        this.remark = command.remark
        this.reqRegYn = command.reqRegYn
        this.agmtRegYn = command.agmtRegYn
        this.mediSbjtNm = command.mediSbjtNm
        this.drNm = command.drNm
        this.sikRoom = command.sikRoom
        this.spcmTakeDtime = command.spcmTakeDtime
        this.spcmCnt = command.spcmCnt
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}