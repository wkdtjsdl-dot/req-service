package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam

interface PatientCustomRepository {
    suspend fun countPatients(searchParam: PatientSearchParam): Long
    suspend fun findPatients(searchParam: PatientSearchParam): List<PatientListInfo>
    suspend fun findPatientById(patientId: String): PatientInfo?
}