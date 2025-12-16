package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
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
    @Operation(summary = "getPatientPage", description = "접수 검사의뢰 수진자 페이징 목록")
    suspend fun getPatientPage(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<PatientListResponse> {
        return patientUseCase.getPatientPage(searchParam, pageable)
    }

    @GetMapping("/list")
    @Operation(summary = "getPatientList", description = "접수 검사의뢰 수진자 전체 목록")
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