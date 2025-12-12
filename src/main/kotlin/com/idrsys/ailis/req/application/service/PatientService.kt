package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.adapter.external.SalesServiceClient
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import com.idrsys.ailis.req.shared.mapper.PatientMapper
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = false)
class PatientService(
    private val patientCustomRepository: PatientCustomRepository,
    private val patientMapper: PatientMapper,
    private val salesServiceClient: SalesServiceClient
) : PatientUseCase {
    @Transactional(readOnly = true)
    override suspend fun getPatientList(searchParam: PatientSearchParam): List<PatientListResponse> {
        var finalSearchParam = searchParam

        if (!searchParam.custCdNm.isNullOrBlank() || !searchParam.deptCd.isNullOrBlank()) {
            val custResponses = salesServiceClient.getCustList(
                custCdNm = searchParam.custCdNm,
                bzoffiCd = searchParam.deptCd  // front에서 보내주는 deptCd = cust_mst.bzoffiCd
            ) ?: emptyList()

            val custCds = custResponses.map { it.custCd } // sales cust_mst.cust_cd
            finalSearchParam = searchParam.copy(custCds = custCds)
        }

        // 환자테이블 조회
        val patients = patientCustomRepository.findPatients(finalSearchParam)

        // rbs_patient.direct_acct_cd = scs_cust_mst.cust_cd → get cust_nm
        val custCds = patients.mapNotNull { it.custCd }.distinct() // rbs_patient.direct_acct_cd
        val custMap = if (custCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = custCds)
                ?.associate { it.custCd to it.custNm }  // Map: sales.cust_mst.cust_cd -> cust_nm
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // 환자테이블 directAcctCd -> cust_nm 으로 치환
        val enrichedPatients = patients.map { patient ->
            patient.copy(custNm = patient.custCd?.let { custMap[it] })
        }

        return enrichedPatients.map(patientMapper::toListResponse)
    }

    @Transactional(readOnly = true)
    override suspend fun findPatientByPatientId(patientId: String): PatientDetailResponse {
        // 1. Get patient basic info
        val patient = patientCustomRepository.findPatientById(patientId)
            ?: throw UserDefinedException("NOT_FOUND","Patient not found with id: $patientId")

        // 2. Get customer info from sales-service
        val custResponses = salesServiceClient.getCustList(custCds = listOf(patient.directAcctCd))
        val custInfo = custResponses?.firstOrNull()
            ?: throw NoSuchElementException("Customer not found with custCd: ${patient.directAcctCd}")

        // 3. Get sales pic info from sales-service
        val salsPicList = salesServiceClient.getSalsPicList(custCd = patient.directAcctCd)

        // 4. Map basic patient info using MapStruct
        val baseResponse = patientMapper.toDetailResponseBase(patient)

        // 5. Build complete response with external data
        return baseResponse.copy(
            // Customer info from sales-service
            custCd = custInfo.custCd,
            custNm = custInfo.custNm,
            telNo = null,  // TODO: Add telNo to SalesCustBasicResponse if needed
            branchCd = null,  // TODO: Add branchCd to SalesCustBasicResponse if needed
            bzoffiCd = custInfo.bzoffiCd,
            // Sales pic info from sales-service
            salsPic = null,  // TODO: Transform salsPicList to SalsPicsResponse
            // Test items and ref items - TODO: Implement after creating repositories
            tstItem = null,
            refItem = null
        )
    }
}