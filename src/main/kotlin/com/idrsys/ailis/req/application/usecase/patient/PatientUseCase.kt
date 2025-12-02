package com.idrsys.ailis.req.application.usecase.patient

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.patient.PatientListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface PatientUseCase {
    suspend fun getPatientPage(searchParam: PatientSearchParam, pageable: Pageable): Page<PatientListResponse>
}