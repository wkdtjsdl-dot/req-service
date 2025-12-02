package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.patient.PatientListResponse
import com.idrsys.ailis.req.application.usecase.patient.PatientUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/patients")
@Tag(name = "PatientController", description = "환자 Controller")
class PatientController(
    private val patientUseCase: PatientUseCase
) {
    @GetMapping
    @Operation(summary = "getPatientPage", description = "환자 관리 목록")
    suspend fun getPatientList(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<PatientListResponse> {
        return patientUseCase.getPatientPage(searchParam, pageable)
    }
}