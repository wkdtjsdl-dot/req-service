package com.idrsys.ailis.req.domain.model

import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoUpdateCommand
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Transient
import org.springframework.data.domain.Persistable
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table("req_scm.rup_excel_info")
class ExcelInfo(
    excelInfoId: String,
    ifId: String,
    custCd: String,
    reqCreateYn: Boolean,
    reqCreateDtime: LocalDateTime?,
    reqCreatorId: String?,
    uploadFileNm: String,
    uploadFilePath: String,
    saveFileNm: String,
    uploadDtime: LocalDateTime,
    uploadUserId: String,
    fileExt: String,
    fileSize: Int,
    creator: String,
    createDtime: LocalDateTime,
    updater: String,
    updateDtime: LocalDateTime
) : Persistable<String> {

    @Id
    @Column("excel_info_id")
    val excelInfoId: String = excelInfoId

    @Column("if_id")
    var ifId: String = ifId
        private set

    @Column("cust_cd")
    var custCd: String = custCd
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

    @Column("upload_file_nm")
    var uploadFileNm: String = uploadFileNm
        private set

    @Column("upload_file_path")
    var uploadFilePath: String = uploadFilePath
        private set

    @Column("save_file_nm")
    var saveFileNm: String = saveFileNm
        private set

    @Column("upload_dtime")
    var uploadDtime: LocalDateTime = uploadDtime
        private set

    @Column("upload_user_id")
    var uploadUserId: String = uploadUserId
        private set

    @Column("file_ext")
    var fileExt: String = fileExt
        private set

    @Column("file_size")
    var fileSize: Int = fileSize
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

    override fun getId(): String = excelInfoId

    override fun isNew(): Boolean = _isNew

    fun update(command: ExcelInfoUpdateCommand, updater: String) {
        this.ifId = command.ifId
        this.custCd = command.custCd
        this.reqCreateYn = command.reqCreateYn
        this.reqCreateDtime = command.reqCreateDtime
        this.reqCreatorId = command.reqCreatorId
        this.uploadFileNm = command.uploadFileNm
        this.uploadFilePath = command.uploadFilePath
        this.saveFileNm = command.saveFileNm
        this.uploadDtime = command.uploadDtime
        this.uploadUserId = command.uploadUserId
        this.fileExt = command.fileExt
        this.fileSize = command.fileSize
        this.updater = updater
        this.updateDtime = LocalDateTime.now()
    }
}
