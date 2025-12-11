package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDate
import java.time.LocalDateTime

@Table("req_scm.rup_excel_req_info")
class ExcelReqInfo(
    excelReqInfoId: String,
    uploadFileInfoId: String,
    ifId: String,
    reqCreateYn: Boolean,
    reqCreateDtime: LocalDateTime?,
    reqCreatorId: String?,
    tstReqDt: LocalDate,
    tstReqNo: String,
    custCd: String,
    directAcctCd: String,
    mediSbjtCd: String,
    mediSbjtNm: String,
    patNm: String,
    patAge: Int,
    patGenderCd: String,
    patRrn1: String,
    patRrn2: String?,
    patRrn3: String?,
    patRrn4: String,
    patRrn5: String,
    hospChartNo: String,
    sikRoom: String,
    drNm: String,
    memo: String,
    spcmTakeDtime: LocalDateTime?,
    tstCd: String?,
    spcmCd: String,
    custTstCd: String,
    custTstNm: String,
    etcData1: String,
    etcData2: String,
    etcData3: String,
    etcData4: String,
    etcData5: String,
    regDivCd: String,
    hospBarcodeNo: String,
    ifSeq: Long?,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("excel_req_info_id")
    val excelReqInfoId: String = excelReqInfoId

    @Column("upload_file_info_id")
    var uploadFileInfoId: String = uploadFileInfoId
        private set

    @Column("if_id")
    var ifId: String = ifId
        private set

    @Column("req_create_yn")
    var reqCreateYn: Boolean = reqCreateYn
        private set

    @Column("req_create_dtime")
    var reqCreateDtime: LocalDateTime? = reqCreateDtime
        private set

    @Column("req_creator_id")
    var reqCreatorId: String? = reqCreatorId
        private set

    @Column("tst_req_dt")
    var tstReqDt: LocalDate = tstReqDt
        private set

    @Column("tst_req_no")
    var tstReqNo: String = tstReqNo
        private set

    @Column("cust_cd")
    var custCd: String = custCd
        private set

    @Column("direct_acct_cd")
    var directAcctCd: String = directAcctCd
        private set

    @Column("medi_sbjt_cd")
    var mediSbjtCd: String = mediSbjtCd
        private set

    @Column("medi_sbjt_nm")
    var mediSbjtNm: String = mediSbjtNm
        private set

    @Column("pat_nm")
    var patNm: String = patNm
        private set

    @Column("pat_age")
    var patAge: Int = patAge
        private set

    @Column("pat_gender_cd")
    var patGenderCd: String = patGenderCd
        private set

    @Column("pat_rrn1")
    var patRrn1: String = patRrn1
        private set

    @Column("pat_rrn2")
    var patRrn2: String? = patRrn2
        private set

    @Column("pat_rrn3")
    var patRrn3: String? = patRrn3
        private set

    @Column("pat_rrn4")
    var patRrn4: String = patRrn4
        private set

    @Column("pat_rrn5")
    var patRrn5: String = patRrn5
        private set

    @Column("hosp_chart_no")
    var hospChartNo: String = hospChartNo
        private set

    @Column("sik_room")
    var sikRoom: String = sikRoom
        private set

    @Column("dr_nm")
    var drNm: String = drNm
        private set

    @Column("memo")
    var memo: String = memo
        private set

    @Column("spcm_take_dtime")
    var spcmTakeDtime: LocalDateTime? = spcmTakeDtime
        private set

    @Column("tst_cd")
    var tstCd: String? = tstCd
        private set

    @Column("spcm_cd")
    var spcmCd: String = spcmCd
        private set

    @Column("cust_tst_cd")
    var custTstCd: String = custTstCd
        private set

    @Column("cust_tst_nm")
    var custTstNm: String = custTstNm
        private set

    @Column("etc_data1")
    var etcData1: String = etcData1
        private set

    @Column("etc_data2")
    var etcData2: String = etcData2
        private set

    @Column("etc_data3")
    var etcData3: String = etcData3
        private set

    @Column("etc_data4")
    var etcData4: String = etcData4
        private set

    @Column("etc_data5")
    var etcData5: String = etcData5
        private set

    @Column("reg_div_cd")
    var regDivCd: String = regDivCd
        private set

    @Column("hosp_barcode_no")
    var hospBarcodeNo: String = hospBarcodeNo
        private set

    @Column("if_seq")
    var ifSeq: Long? = ifSeq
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

    override fun getId(): String = excelReqInfoId

    override fun isNew(): Boolean = _isNew

    fun update(command: ExcelReqInfoUpdateCommand, updater: String) {
        this.uploadFileInfoId = command.uploadFileInfoId
        this.ifId = command.ifId
        this.reqCreateYn = command.reqCreateYn
        this.reqCreateDtime = command.reqCreateDtime
        this.reqCreatorId = command.reqCreatorId
        this.tstReqDt = command.tstReqDt
        this.tstReqNo = command.tstReqNo
        this.custCd = command.custCd
        this.directAcctCd = command.directAcctCd
        this.mediSbjtCd = command.mediSbjtCd
        this.mediSbjtNm = command.mediSbjtNm
        this.patNm = command.patNm
        this.patAge = command.patAge
        this.patGenderCd = command.patGenderCd
        this.patRrn1 = command.patRrn1
        this.patRrn2 = command.patRrn2
        this.patRrn3 = command.patRrn3
        this.patRrn4 = command.patRrn4
        this.patRrn5 = command.patRrn5
        this.hospChartNo = command.hospChartNo
        this.sikRoom = command.sikRoom
        this.drNm = command.drNm
        this.memo = command.memo
        this.spcmTakeDtime = command.spcmTakeDtime
        this.tstCd = command.tstCd
        this.spcmCd = command.spcmCd
        this.custTstCd = command.custTstCd
        this.custTstNm = command.custTstNm
        this.etcData1 = command.etcData1
        this.etcData2 = command.etcData2
        this.etcData3 = command.etcData3
        this.etcData4 = command.etcData4
        this.etcData5 = command.etcData5
        this.regDivCd = command.regDivCd
        this.hospBarcodeNo = command.hospBarcodeNo
        this.ifSeq = command.ifSeq
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
