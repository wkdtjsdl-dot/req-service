package com.idrsys.ailis.req.application.required.repository.refItem

import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import java.time.LocalDate

interface RefItemCustomRepository {
    suspend fun findRefItemsByPatient(tstReqDt: LocalDate, tstReqNo: Long): List<RefItemInfo>
}
