package com.idrsys.ailis.req.application.required.repository.tstItem

import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import java.time.LocalDate

interface TstItemCustomRepository {
    suspend fun findTstItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemInfo>
    suspend fun deleteByTstReqDtAndTstReqNoAndTstCd(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Int
}
