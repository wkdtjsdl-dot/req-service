package com.idrsys.ailis.req.domain.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rbs_patient_hst")
class PatientHst(
    patientHstId: String,
    hstCd: String,
    hstMemo: String,
    worker: String,
    workDtime: LocalDateTime,
    limsApplyYn: Boolean,
    limsApplyDtime: LocalDateTime?,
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
    @Column("patient_hst_id")
    val patientHstId: String = patientHstId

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

    @Column("tst_req_path_cd")
    val tstReqPathCd: String? = tstReqPathCd

    @Column("tst_req_div_cd")
    val tstReqDivCd: String? = tstReqDivCd

    @Column("tst_req_stat_cd")
    val tstReqStatCd: String? = tstReqStatCd

    @Column("pat_nm")
    val patNm: String? = patNm

    @Column("pat_rrn1")
    val patRrn1: String? = patRrn1

    @Column("pat_rrn2")
    val patRrn2: String? = patRrn2

    @Column("pat_gender_cd")
    val patGenderCd: String? = patGenderCd

    @Column("pat_bday")
    val patBday: LocalDate? = patBday

    @Column("pat_age")
    val patAge: Int? = patAge

    @Column("pat_email")
    val patEmail: String? = patEmail

    @Column("direct_acct_cd")
    val directAcctCd: String = directAcctCd

    @Column("direct_acct_bar")
    val directAcctBar: String? = directAcctBar

    @Column("cust_cd")
    val custCd: String? = custCd

    @Column("hosp_chart_no")
    val hospChartNo: String? = hospChartNo

    @Column("memo")
    val memo: String? = memo

    @Column("report_lan_cd")
    val reportLanCd: String = reportLanCd

    @Column("remark")
    val remark: String? = remark

    @Column("req_reg_yn")
    val reqRegYn: Boolean = reqRegYn

    @Column("agmt_reg_yn")
    val agmtRegYn: Boolean = agmtRegYn

    @Column("medi_sbjt_nm")
    val mediSbjtNm: String? = mediSbjtNm

    @Column("dr_nm")
    val drNm: String? = drNm

    @Column("sik_room")
    val sikRoom: String? = sikRoom

    @Column("spcm_take_dtime")
    val spcmTakeDtime: LocalDateTime? = spcmTakeDtime

    @Column("spcm_cnt")
    val spcmCnt: Int? = spcmCnt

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

    override fun getId(): String = patientHstId

    override fun isNew(): Boolean = _isNew
}
