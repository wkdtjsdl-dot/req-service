package com.idrsys.ailis.req.application.required.repository.tstLinkRst

import com.idrsys.ailis.req.domain.model.TstLinkRst
import java.time.LocalDate

interface TstLinkRstRepository {
    suspend fun save(entity: TstLinkRst): TstLinkRst
    suspend fun deleteAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)
}
