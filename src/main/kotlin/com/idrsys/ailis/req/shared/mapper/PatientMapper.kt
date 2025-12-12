package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface PatientMapper {
    fun toListResponse(patientListInfo: PatientListInfo): PatientListResponse

    fun toDetailResponseBase(patientInfo: PatientInfo): PatientDetailResponse
}