package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/patients")
@Tag(name = "PatientController", description = "환자 Controller")
class PatientController(
    private val patientUseCase: PatientUseCase
) {
    @GetMapping
    @Operation(summary = "getPatientList", description = "접수 검사의뢰 수진자 목록")
    suspend fun getPatientList(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientSearchParam
    ): List<PatientListResponse> {
        return patientUseCase.getPatientList(searchParam)
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "getPatientDetail", description = "접수 검사의뢰 수진자 조회")
    suspend fun findPatientByPatientId(
        @PathVariable patientId: String,
    ): PatientDetailResponse {
        return patientUseCase.findPatientByPatientId(patientId)
    }
}