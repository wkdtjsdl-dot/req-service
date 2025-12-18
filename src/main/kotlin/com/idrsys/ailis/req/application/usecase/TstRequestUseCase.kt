package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.patient.PatientRegisterCommand
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse

interface TstRequestUseCase {
    suspend fun registerRequest(
        command: PatientRegisterCommand,
        creator: String
    ): TstRequestDetailResponse

    suspend fun findRequestByTstReqDtAndTstReqNo(tstReqDt: String, tstReqNo: Long): TstRequestDetailResponse
}