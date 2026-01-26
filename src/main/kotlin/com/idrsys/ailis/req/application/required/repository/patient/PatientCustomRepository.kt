package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.application.dto.query.PatientDetail
import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.domain.model.Patient
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface PatientCustomRepository {
    suspend fun countPatients(searchParam: PatientSearchParam): Long
    suspend fun findPatients(searchParam: PatientSearchParam, pageable: Pageable = Pageable.unpaged()): List<PatientListInfo>
    suspend fun findPatientByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): PatientInfo?
    suspend fun findPatientsByTstReqDtAndTstReqNoPairs(pairs: List<Pair<LocalDate, Long>>): List<PatientInfo>
    suspend fun findPatientDetailById(id: String): PatientDetail?
    suspend fun findPatientEntityByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Patient?
    /**
     * 특정 의뢰일자의 최대 의뢰번호를 조회
     * @param tstReqDt 의뢰일자
     * @return 최대 의뢰번호 (없으면 null)
     * @deprecated ReqNoMstRepository.getNextTstReqNo()를 사용하세요. 영업소별 채번으로 변경되었습니다.
     */
    suspend fun findMaxTstReqNoByTstReqDt(tstReqDt: LocalDate): Long?
}