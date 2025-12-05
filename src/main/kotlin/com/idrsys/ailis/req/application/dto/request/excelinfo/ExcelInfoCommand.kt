package com.idrsys.ailis.req.application.dto.request.excelinfo

import java.time.LocalDateTime

data class ExcelInfoUpdateCommand(
    val ifId: String,
    val custCd: String,
    val reqCreateYn: Boolean,
    val reqCreateDtime: LocalDateTime?,
    val reqCreatorId: String?,
    val uploadFileNm: String,
    val uploadFilePath: String,
    val saveFileNm: String,
    val uploadDtime: LocalDateTime,
    val uploadUserId: String,
    val fileExt: String,
    val fileSize: Int
)
