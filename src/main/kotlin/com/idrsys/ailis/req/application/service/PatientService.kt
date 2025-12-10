package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.adapter.external.SalesServiceClient
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import com.idrsys.ailis.req.shared.mapper.PatientMapper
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
}