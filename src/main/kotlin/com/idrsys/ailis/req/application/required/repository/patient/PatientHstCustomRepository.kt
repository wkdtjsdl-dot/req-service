package com.idrsys.ailis.req.application.required.repository.patient

import java.time.LocalDate

interface PatientHstCustomRepository {
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
}