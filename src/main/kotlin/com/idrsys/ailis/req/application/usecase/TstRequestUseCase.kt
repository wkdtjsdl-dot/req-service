package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestConfirmCommand
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import java.time.LocalDate

interface TstRequestUseCase {
    suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestDetailResponse

    suspend fun confirmTstRequest(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: TstRequestConfirmCommand,
        updater: String
    ): TstRequestDetailResponse

    // 의뢰일자 , 의뢰번호 조회
    suspend fun findTstRequestByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): TstRequestDetailResponse

    // 의뢰일자, 의뢰번호 리스트 조건으로 "의뢰일자, 의뢰번호" 별 기존 단건 조회 리스트로 리턴
    suspend fun findTstRequests(searchParams: List<TstRequestSearchParam>): List<TstRequestDetailResponse>

    // 의뢰일자, 의뢰번호 리스트 조건으로 "의뢰일자, 의뢰번호" 일괄 삭제
    suspend fun deleteTstRequests(searchParams: List<TstRequestSearchParam>, worker: String)

}