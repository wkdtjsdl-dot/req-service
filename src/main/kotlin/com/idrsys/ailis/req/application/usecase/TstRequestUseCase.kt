package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.patient.PatientRegisterCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstReqeustSearchParam
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import java.time.LocalDate

interface TstRequestUseCase {
    suspend fun saveTstRequest(
        command: PatientRegisterCommand,
        creator: String
    ): TstRequestDetailResponse

    // 의뢰일자 , 의뢰번호 조회
    suspend fun findTstRequestByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): TstRequestDetailResponse

    // 의뢰일자, 의뢰번호 리스트 조건으로 "의뢰일자, 의뢰번호" 별 기존 단건 조회 리스트로 리턴
    suspend fun findTstRequests(searchParams: List<TstReqeustSearchParam>): List<TstRequestDetailResponse>

    // 의뢰일자, 의뢰번호 리스트 조건으로 "의뢰일자, 의뢰번호" 일괄 삭제
    suspend fun deleteTstRequests(searchParams: List<TstReqeustSearchParam>, worker: String)

}