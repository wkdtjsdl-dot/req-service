package com.idrsys.ailis.req.application.required.repository.refItem

import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import java.time.LocalDate

interface RefItemCustomRepository {
    suspend fun findRefItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<RefItemInfo>
    suspend fun findRefItemsByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<RefItemInfo>
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndRefCds(tstReqDt: LocalDate, tstReqNo: Long, refCds: List<String>): Int
    suspend fun findRefItemsByTstReqDtAndTstReqNoPairs(tstReqDtAndTstReqNoPairs: List<Pair<LocalDate, Long>>): List<RefItemInfo>
}
