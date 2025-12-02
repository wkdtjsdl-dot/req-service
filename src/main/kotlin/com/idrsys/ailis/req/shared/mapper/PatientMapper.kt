package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.response.patient.PatientListResponse
import com.idrsys.ailis.req.domain.model.Patient
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface PatientMapper {
    fun toListResponse(patientInfo: PatientInfo): PatientListResponse
}