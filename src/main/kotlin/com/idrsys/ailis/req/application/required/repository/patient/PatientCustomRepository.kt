package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import org.springframework.data.domain.Pageable

interface PatientCustomRepository {
    suspend fun countPatients(searchParam: PatientSearchParam): Long
    suspend fun findPatients(searchParam: PatientSearchParam, pageable: Pageable = Pageable.unpaged()): List<PatientListInfo>
    suspend fun findPatientByTstReqDtAndTstReqNo(tstReqDt: String, tstReqNo: Long): PatientInfo?
}