package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.patient.PatientListResponse
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.usecase.patient.PatientUseCase
import com.idrsys.ailis.req.shared.mapper.PatientMapper
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PatientService(
    private val patientCustomRepository: PatientCustomRepository,
    private val patientMapper: PatientMapper
) : PatientUseCase {
    override suspend fun getPatientPage(searchParam: PatientSearchParam, pageable: Pageable): Page<PatientListResponse> {
        val total = patientCustomRepository.countPatients(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val responses = patientCustomRepository.findPatients(searchParam, pageable)
            .map { patientMapper.toListResponse(it) }
            .toList()

        return PageImpl(responses, pageable, total)
    }
}