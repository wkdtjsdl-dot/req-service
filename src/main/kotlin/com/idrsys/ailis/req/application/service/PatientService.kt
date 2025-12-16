package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.adapter.external.BaseServiceClient
import com.idrsys.ailis.req.adapter.external.SalesServiceClient
import com.idrsys.ailis.req.adapter.external.TstServiceClient
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import com.idrsys.ailis.req.shared.mapper.PatientMapper
import com.idrsys.ailis.req.shared.mapper.RefItemMapper
import com.idrsys.ailis.req.shared.mapper.TstItemMapper
import com.idrsys.web.exception.UserDefinedException
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = false)
 class PatientService(
    private val patientCustomRepository: PatientCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val refItemCustomRepository: RefItemCustomRepository,
    private val patientMapper: PatientMapper,
    private val tstItemMapper: TstItemMapper,
    private val refItemMapper: RefItemMapper,
    private val baseServiceClient: BaseServiceClient,
    private val salesServiceClient: SalesServiceClient,
    private val tstServiceClient: TstServiceClient
) : PatientUseCase {
    @Transactional(readOnly = true)
    override suspend fun getPatientList(searchParam: PatientSearchParam): List<PatientListResponse> {
        var finalSearchParam = searchParam

        // searchParam 영역
        if (!searchParam.custCdNm.isNullOrBlank() || !searchParam.deptCd.isNullOrBlank()) {
            val custResponses = salesServiceClient.getCustList(
                custCdNm = searchParam.custCdNm, // 고객코드 입력값 cd,nm like
                bzoffiCd = searchParam.deptCd  // front에서 보내주는 deptCd = cust_mst.bzoffiCd
            ) ?: emptyList()

            val custCds = custResponses.map { it.custCd } // sales cust_mst.cust_cd
            finalSearchParam = searchParam.copy(custCds = custCds)
        }

        // 환자테이블 조회
        val patients = patientCustomRepository.findPatients(finalSearchParam)

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd }).distinct()

        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        // sals-service cust_mst custCd-custNm 맵핑
        val custMap = custResponses.associate { it.custCd to it.custNm }

        // sals-service cust_mst bzoffiCd list 추출
        val bzoffiCds = custResponses.mapNotNull { it.bzoffiCd }.distinct()

        // base-service deptCd-deptNm 맵핑
        val bzoffiMap = if (bzoffiCds.isNotEmpty()) {
            baseServiceClient.getDepartmentsByIds(bzoffiCds)
                ?.associate { it.deptCd to it.deptNm }  // Map: bzoffiCd -> bzoffiNm (deptNm)
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // sals-service cust_mst cust_cd - bzoffiCd 맵핑
        val custBzoffiMap = custResponses.associate { it.custCd to it.bzoffiCd }

        // directAcctCd -> directAcctNm, custCd -> custNm, and bzoffiCd -> bzoffiNm 치환
        val enrichedPatients = patients.map { patient ->
            val bzoffiCd = custBzoffiMap[patient.custCd]
            patient.copy(
                directAcctNm = custMap[patient.directAcctCd],
                custNm = patient.custCd.let { custMap[it] },
                bzoffiCd = bzoffiCd,
                bzoffiNm = bzoffiCd?.let { bzoffiMap[it] } // bzoffiCd's dept_nm
            )
        }

        return enrichedPatients.map(patientMapper::toListResponse)
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientPage(
        searchParam: PatientSearchParam,
        pageable: Pageable
    ): Page<PatientListResponse> {
        var finalSearchParam = searchParam

        // Step 1: 외부 서비스에서 고객 정보 조회 (기존 로직)
        if (!searchParam.custCdNm.isNullOrBlank() || !searchParam.deptCd.isNullOrBlank()) {
            val custResponses = salesServiceClient.getCustList(
                custCdNm = searchParam.custCdNm,
                bzoffiCd = searchParam.deptCd
            ) ?: emptyList()

            val custCds = custResponses.map { it.custCd }
            finalSearchParam = searchParam.copy(custCds = custCds)
        }

        // Step 2: 전체 건수 조회
        val total = patientCustomRepository.countPatients(finalSearchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // Step 3: 페이징된 데이터 조회
        val patients = patientCustomRepository.findPatients(finalSearchParam, pageable)

        // Step 4: 고객/영업소 정보 맵핑 (기존 enrichment 로직)
        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd })
            .filterNotNull()
            .distinct()

        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        val custMap = custResponses.associate { it.custCd to it.custNm }
        val bzoffiCds = custResponses.mapNotNull { it.bzoffiCd }.distinct()

        val bzoffiMap = if (bzoffiCds.isNotEmpty()) {
            baseServiceClient.getDepartmentsByIds(bzoffiCds)
                ?.associate { it.deptCd to it.deptNm }
                ?: emptyMap()
        } else {
            emptyMap()
        }

        val custBzoffiMap = custResponses.associate { it.custCd to it.bzoffiCd }

        // Step 5: Enrichment
        val enrichedPatients = patients.map { patient ->
            val bzoffiCd = custBzoffiMap[patient.custCd]
            patient.copy(
                directAcctNm = custMap[patient.directAcctCd],
                custNm = custMap[patient.custCd],
                bzoffiCd = bzoffiCd,
                bzoffiNm = bzoffiCd?.let { bzoffiMap[it] }
            )
        }

        // Step 6: PageImpl 생성 후 반환
        return PageImpl(
            enrichedPatients.map(patientMapper::toListResponse),
            pageable,
            total
        )
    }

    @Transactional(readOnly = true)
    override suspend fun findPatientByPatientId(patientId: String): PatientDetailResponse {
        // 1. 수진자 기본정보
        val patient = patientCustomRepository.findPatientById(patientId)
            ?: throw UserDefinedException("NOT_FOUND","Patient not found with id: $patientId")

        // 2. 고객
        val custResponses = salesServiceClient.getCustList(custCds = listOfNotNull(patient.custCd))
        val custInfo = custResponses?.firstOrNull()
            ?: throw UserDefinedException("NOT_FOUND","Customer not found with custCd: ${patient.custCd}")

        // 3. 영업담당자 from sales-service
        val salsPicList = salesServiceClient.getSalsPicList(custCd = patient.custCd!!)

        // 4. 검사항목 1:N
        val tstItems = tstItemCustomRepository.findTstItemsByPatient(patient.tstReqDt, patient.tstReqNo)

        // 5. 참조항목 1:N
        val refItems = refItemCustomRepository.findRefItemsByPatient(patient.tstReqDt, patient.tstReqNo)

        // 6. 검사명 from tst-service
        val tstCds = tstItems.map { it.tstCd }.distinct()
        val tstNmMap = if (tstCds.isNotEmpty()) {
            tstServiceClient.findTestItemByTestCode(tstCds)
                ?.associate { it.tstCd to it.tstNm }
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // 7. 참조명 from tst-service
        val refItemCds = refItems.map { it.refCd }.distinct()
        val refNmMap = if (refItemCds.isNotEmpty()) {
            tstServiceClient.findRefItemByRefItemCode(refItemCds)
                ?.associate { it.refCd to it.refNm }
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // 8. 검사명 치환된 검사항목 (DB fields + enriched name)
        val enrichedTstItems = if (tstCds.isEmpty()) {
            null
        } else {
            tstItems.map { tstItem ->
                tstItemMapper.toResponse(tstItem, tstNmMap[tstItem.tstCd] ?: "")
            }
        }

        // 9. 참조명 치환된 참조항목 (DB fields + enriched name)
        val enrichedRefItems = if (refItemCds.isEmpty()) {
            null
        } else {
            refItems.map { refItem ->
                refItemMapper.toResponse(refItem, refNmMap[refItem.refCd] ?: "")
            }
        }

        // 10. 수진자 기본정보 MapStruct
        val baseResponse = patientMapper.toDetailResponse(patient)

        // 11. Build complete response with external data
        return baseResponse.copy(
            // 고객정보 from sales-service
            custCd = custInfo.custCd,
            custNm = custInfo.custNm,
            telNo = custInfo.telNo,
            branchCd = custInfo.branchCd,
            bzoffiCd = custInfo.bzoffiCd,
            // 영업담당자 from sales-service
            salsPics = salsPicList,
            // 검사항목 and 참조항목 - tst-serivce에서 받아온 검사명,참조명 치환된 리스트
            tstItems = enrichedTstItems,
            refItems = enrichedRefItems
        )
    }
}