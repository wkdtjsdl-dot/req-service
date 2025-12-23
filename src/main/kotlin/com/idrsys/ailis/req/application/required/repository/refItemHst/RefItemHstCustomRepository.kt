package com.idrsys.ailis.req.application.required.repository.refItemHst

import java.time.LocalDate

interface RefItemHstCustomRepository {
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
}
