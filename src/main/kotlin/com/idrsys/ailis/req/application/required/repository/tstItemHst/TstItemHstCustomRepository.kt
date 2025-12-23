package com.idrsys.ailis.req.application.required.repository.tstItemHst

import java.time.LocalDate

interface TstItemHstCustomRepository {
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
}
