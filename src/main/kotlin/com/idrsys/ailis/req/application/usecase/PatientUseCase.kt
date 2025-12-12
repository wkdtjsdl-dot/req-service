package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse

interface PatientUseCase {
    suspend fun getPatientList(searchParam: PatientSearchParam): List<PatientListResponse>
    suspend fun findPatientByPatientId(patientId: String): PatientDetailResponse
}