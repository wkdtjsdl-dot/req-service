package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.patient.PatientRegisterCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstReqeustSearchParam
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse

interface TstRequestUseCase {
    suspend fun registerRequest(
        command: PatientRegisterCommand,
        creator: String
    ): TstRequestDetailResponse

    // 의뢰일자 , 의뢰번호 조회
    suspend fun findRequestByTstReqDtAndTstReqNo(tstReqDt: String, tstReqNo: Long): TstRequestDetailResponse

    // 의뢰일자, 의뢰번호 리스트 조건으로 "의뢰일자, 의뢰번호" 별 기존 단건 조회 리스트로 리턴
    suspend fun findRequests(searchParams: List<TstReqeustSearchParam>): List<TstRequestDetailResponse>

}