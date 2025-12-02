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
    @Id
    @Column("patient_id")
    val patientId: String,

    @Column("tst_req_dt")
    val tstReqDt: LocalDate,

    @Column("tst_req_no")
    val tstReqNo: Long,

    @Column("tst_req_path_cd")
    var tstReqPathCd: String?,

    @Column("tst_req_div_cd")
    var tstReqDivCd: String?,

    @Column("tst_req_stat_cd")
    var tstReqStatCd: String?,

    @Column("pat_nm")
    var patNm: String?,

    @Column("pat_rrn1")
    var patRrn1: String?,

    @Column("pat_rrn2")
    var patRrn2: String?,

    @Column("pat_gender_cd")
    var patGenderCd: String?,

    @Column("pat_bday")
    var patBday: LocalDate?,

    @Column("pat_age")
    var patAge: Int?,

    @Column("pat_email")
    var patEmail: String?,

    @Column("direct_acct_cd")
    var directAcctCd: String,

    @Column("direct_acct_bar")
    var directAcctBar: String?,

    @Column("cust_cd")
    var custCd: String?,

    @Column("hosp_chart_no")
    var hospChartNo: String?,

    @Column("memo")
    var memo: String?,

    @Column("report_lan_cd")
    var reportLanCd: String,

    @Column("remark")
    var remark: String?,

    @Column("req_reg_yn")
    var reqRegYn: Boolean,

    @Column("agmt_reg_yn")
    var agmtRegYn: Boolean,

    @Column("medi_sbjt_nm")
    var mediSbjtNm: String?,

    @Column("dr_nm")
    var drNm: String?,

    @Column("sik_room")
    var sikRoom: String?,

    @Column("spcm_take_dtime")
    var spcmTakeDtime: LocalDateTime?,

    @Column("spcm_cnt")
    var spcmCnt: Int?,

    @Column("creator")
    var creator: String,

    @Column("create_dtime")
    var createDtime: LocalDateTime,

    @Column("updater")
    var updater: String,

    @Column("updat_dtime")
    var updateDtime: LocalDateTime
) : Persistable<String> {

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