package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface PatientCustomRepository {
    suspend fun countPatients(searchParam: PatientSearchParam): Long
    fun findPatients(searchParam: PatientSearchParam, pageable: Pageable): Flow<PatientInfo>
}