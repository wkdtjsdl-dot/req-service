package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface PatientUseCase {
    suspend fun getPatientList(searchParam: PatientSearchParam): List<PatientListResponse>
    suspend fun getPatientPage(searchParam: PatientSearchParam, pageable: Pageable): Page<PatientListResponse>
    suspend fun findPatientByPatientId(patientId: String): PatientDetailResponse
}