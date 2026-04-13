package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.req.application.dto.query.PatientHstListInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.query.TestRequestExcelInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientBatchLookupKey
import com.idrsys.ailis.req.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientHstSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.req.application.dto.response.PatientBatchLookupResult
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientDocumentFileDto
import com.idrsys.ailis.req.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.req.application.dto.response.PatientHstListResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.dto.response.TestRequestExcelResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import com.idrsys.ailis.req.shared.mapper.PatientHstMapper
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.idrsys.ailis.req.shared.mapper.PatientMapper
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private fun computeGenomeRegNo(tstReqDt: LocalDate, tstReqNo: Long): String {
    val reqNoStr = tstReqNo.toString()
    if (reqNoStr.length > 7) return ""
    val datePart = tstReqDt.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
    val officeCd = reqNoStr.take(3)
    val seq = reqNoStr.drop(3).padStart(4, '0')
    return "$datePart-$officeCd-$seq"
}

@Service
@Transactional(readOnly = false)
class PatientService(
    private val patientCustomRepository: PatientCustomRepository,
    private val patientHstCustomRepository: PatientHstCustomRepository,
    private val patientRepository: PatientRepository,
    private val baseServiceClient: BaseServicePort,
    private val salesServiceClient: SalesServicePort,
    private val patientMapper: PatientMapper,
    private val patientHstMapper: PatientHstMapper
) : PatientUseCase {

    // RO_SLCP 역할을 가진 사용자는 본인의 영업소(deptCd)로 강제 필터링
    private suspend fun applyRoleBasedFilter(searchParam: PatientSearchParam, auth: AuthenticationAdmin): PatientSearchParam {
        if (!auth.roleCodes.contains("RO_SLCP")) return searchParam
        val userDeptCd = baseServiceClient.getUser(auth.adminId)?.deptCd ?: return searchParam
        return searchParam.copy(deptCd = userDeptCd)
    }

    // 검사의뢰등록, 검사의뢰조회 공통 inner 조회조건
    private suspend fun enrichSearchParamWithCustCds(
        searchParam: PatientSearchParam,
    ): PatientSearchParam {
        var custCdsFromCust = emptyList<String>()
        var directAcctCdsFromCust = emptyList<String>()
        var directAcctCdsFromAutoComplete = emptyList<String>()
        var custCdsFromSalesPic = emptyList<String>()
        var creators = emptyList<String>()
        // 1. directAcct autocomplete (directAcctCdNm) - 2-step like sales rep search
        if (!searchParam.directAcctCdNm.isNullOrBlank()) {
            directAcctCdsFromAutoComplete = (salesServiceClient.getDirectAcctAutoCompleteList(
                directAcctCdNm = searchParam.directAcctCdNm
            ) ?: emptyList()).mapNotNull { it.directAcctCd }.distinct()
        }

        // 2. sales custmst inner (custCdNm, deptCd) - lightweight ID-only call
        if (!searchParam.custCdNm.isNullOrBlank() || !searchParam.deptCd.isNullOrBlank()) {
            val custIdResponses = salesServiceClient.getCustList(
                custCdNm = searchParam.custCdNm,
                bzoffiCd = searchParam.deptCd
            ) ?: emptyList()
            custCdsFromCust = custIdResponses.mapNotNull { it.custCd }
            directAcctCdsFromCust = custIdResponses.mapNotNull { it.directAcctCd }
        }

        // 3. sales salsInfo inner (empUserId, empUserIdNm)
        if (!searchParam.empUserId.isNullOrBlank() || !searchParam.empUserIdNm.isNullOrBlank()) {
            val empUserIds = mutableListOf<String>()

            // Step 1: 영업담당자 자동완성 미선택 like 검색시 empUserIds autoCompleteList 통해 empUserIds 만듬
            if (!searchParam.empUserIdNm.isNullOrBlank()) {
                val salsPicAutoCompleteResponses = salesServiceClient.getSalsPicAutoCompleteList(
                    empUserIdNm = searchParam.empUserIdNm
                ) ?: emptyList()
                empUserIds.addAll(salsPicAutoCompleteResponses.map { it.empUserId })
            }

            // 해당 영업담당자들의 custCds 취합
            if (empUserIds.isNotEmpty()) {
                val salsPicResponses = salesServiceClient.getSalsPicList(
                    empUserIds = empUserIds.distinct(),  // IN query
                    empUserId = searchParam.empUserId   // eq query
                ) ?: emptyList()
                custCdsFromSalesPic = salsPicResponses.mapNotNull { it.custCd }.distinct()
            }
        }

        // 4. custMst 조건조회 salsPic 조건조회로 모은 custCds 취합, directAcct autocomplete + custMst 조건조회로 가져온 directAcctCds 취합
        val allCustCds = (custCdsFromCust + custCdsFromSalesPic).distinct()
        val allDirectAcctCds = (directAcctCdsFromAutoComplete + directAcctCdsFromCust).distinct()

        // 5: 등록자 자동완성 미선택 like 검색시 userAutoCompleteList 통해 creators 만듬
        if (!searchParam.creatorNm.isNullOrBlank()) {
            val userAutoCompleteResponses = baseServiceClient.getUserAutoCompleteList(
                creatorNm = searchParam.creatorNm
            ) ?: emptyList()
            creators = userAutoCompleteResponses.mapNotNull { it.userId }.distinct()
        }

        // 6. 조건이 하나라도 있으면 searchParam에 반영
        return if (allCustCds.isEmpty() && allDirectAcctCds.isEmpty() && creators.isEmpty()) {
            searchParam
        } else {
            searchParam.copy(
                custCds = allCustCds,
                directAcctCds = allDirectAcctCds,
                creators = creators
            )
        }
    }

    // 환자 목록에 고객/영업소 정보 치환
    private suspend fun enrichPatientsWithCustomerInfo(patients: List<PatientListInfo>): List<PatientListInfo> {
        if (patients.isEmpty()) return emptyList()

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd }).distinct()

        // 조회된 unique 값들의 nm 치환용으로 재호출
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
        return patients.map { patient ->
            val bzoffiCd = custBzoffiMap[patient.custCd]
            patient.copy(
                directAcctNm = custMap[patient.directAcctCd],
                custNm = custMap[patient.custCd],
                bzoffiCd = bzoffiCd,
                bzoffiNm = bzoffiCd?.let { bzoffiMap[it] }
            )
        }
    }

    private suspend fun enrichPatientDocumentStatusWithCustInfo(
        patients: List<PatientDocumentStatusInfo>
    ): List<PatientDocumentStatusInfo> {
        if (patients.isEmpty()) return emptyList()

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd }).distinct()

        // 조회된 unique 값들의 nm 치환용으로 재호출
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
        return patients.map { patient ->
            val bzoffiCd = custBzoffiMap[patient.custCd]
            patient.copy(
                directAcctNm = custMap[patient.directAcctCd],
                custNm = custMap[patient.custCd],
                bzoffiCd = bzoffiCd,
                bzoffiNm = bzoffiCd?.let { bzoffiMap[it] }
            )
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientList(searchParam: PatientSearchParam, auth: AuthenticationAdmin): List<PatientListResponse> {
        val roleFilteredParam = applyRoleBasedFilter(searchParam, auth)
        val finalSearchParam = enrichSearchParamWithCustCds(roleFilteredParam)
        val patients = patientCustomRepository.findPatients(finalSearchParam)
        val enrichedPatients = enrichPatientsWithCustomerInfo(patients)
        val systemCodeMaps = fetchSystemCodeMaps()
        return enrichedPatients.map { patient ->
            patientMapper.toListResponse(patient.copy(
                tstReqStatNm = patient.tstReqStatCd?.let { systemCodeMaps.tstReqStatNameByCd[it] ?: it }
            ))
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientPage(
        searchParam: PatientSearchParam,
        pageable: Pageable,
        auth: AuthenticationAdmin
    ): Page<PatientListResponse> {
        val roleFilteredParam = applyRoleBasedFilter(searchParam, auth)
        val finalSearchParam = enrichSearchParamWithCustCds(roleFilteredParam)

        // 전체 건수 조회
        val total = patientCustomRepository.countPatients(finalSearchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 페이징된 데이터 조회
        val patients = patientCustomRepository.findPatients(finalSearchParam, pageable)
        val enrichedPatients = enrichPatientsWithCustomerInfo(patients)
        val systemCodeMaps = fetchSystemCodeMaps()

        // PageImpl 생성 후 반환
        return PageImpl(
            enrichedPatients.map { patient ->
                patientMapper.toListResponse(patient.copy(
                    tstReqStatNm = patient.tstReqStatCd?.let { systemCodeMaps.tstReqStatNameByCd[it] ?: it }
                ))
            },
            pageable,
            total
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientDetail(patientId: String): PatientDetailResponse {
        val patientDetail = patientCustomRepository.findPatientDetailById(patientId)
            ?: throw IllegalArgumentException("Patient not found: $patientId")
        return patientMapper.toDetailResponse(patientDetail)
    }

    override suspend fun updatePatient(
        patientId: String,
        command: PatientUpdateCommand,
        updater: String
    ): String {
        val patient = patientRepository.findById(patientId)
            ?: throw IllegalArgumentException("Patient not found: $patientId")
        patient.update(command, updater)
        patientRepository.save(patient)
        return patientId
    }

    override suspend fun updatePatientFileGroup(
        patientId: String,
        fileGroupId: String?,
        updater: String,
        reqRegYn: Boolean?,
        agmtRegYn: Boolean?,
    ): String {
        val patient = patientRepository.findById(patientId)
            ?: throw IllegalArgumentException("Patient not found: $patientId")
        patient.updateAtchFileGrupId(fileGroupId, updater, reqRegYn, agmtRegYn)
        patientRepository.save(patient)
        return patientId
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientDocumentStatusPage(
        searchParam: PatientDocumentSearchParam,
        pageable: Pageable,
        auth: AuthenticationAdmin
    ): Page<PatientDocumentStatusResponse> {
        val filteredParam = if (auth.roleCodes.contains("RO_SLCP")) {
            val userDeptCd = baseServiceClient.getUser(auth.adminId)?.deptCd
            if (userDeptCd != null) {
                val custCds = salesServiceClient.getCustList(bzoffiCd = userDeptCd)
                    ?.mapNotNull { it.custCd } ?: emptyList()
                searchParam.copy(custCds = custCds)
            } else searchParam
        } else searchParam
        val total = patientCustomRepository.countPatientDocumentStatus(filteredParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val patients = patientCustomRepository.findPatientDocumentStatus(filteredParam, pageable)
        val enrichedPatients = enrichPatientDocumentStatusWithCustInfo(patients)

        val fileGroupIds = enrichedPatients.mapNotNull { it.atchFileGrupId }
        val fileGroups = if (fileGroupIds.isNotEmpty()) {
            baseServiceClient.getAttachedFilesByGroupList(fileGroupIds) ?: emptyList()
        } else {
            emptyList()
        }
        val fileGroupMap = fileGroups.associate { it.atchFileGrupId to it.files }

        val responses = enrichedPatients.map { patient ->
            val response = patientMapper.toPatientDocumentStatusResponse(patient)
            val files = fileGroupMap[patient.atchFileGrupId]
            response.copy(files = files?.map { PatientDocumentFileDto(it.atchFileId, it.addInfoCd) } ?: emptyList())
        }

        return PageImpl(
            responses,
            pageable,
            total
        )
    }

    // Hst

    @Transactional(readOnly = true)
    override suspend fun getPatientHstPage(
        searchParam: PatientHstSearchParam,
        pageable: Pageable
    ): Page<PatientHstListResponse> {

        // 전체 건수 조회
        val total = patientHstCustomRepository.countPatientHsts(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 페이징된 데이터 조회
        val patientHsts = patientHstCustomRepository.findPatientHsts(searchParam, pageable)
        val enrichedPatientHsts = enrichPatientHstsWithCustomerInfo(patientHsts)

        // PageImpl 생성 후 반환
        return PageImpl(
            enrichedPatientHsts.map(patientHstMapper::toHstListResponse),
            pageable,
            total
        )
    }

    private suspend fun enrichPatientHstsWithCustomerInfo(patientHsts: List<PatientHstListInfo>): List<PatientHstListInfo> {
        if (patientHsts.isEmpty()) return emptyList()

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (patientHsts.map { it.directAcctCd } + patientHsts.map { it.custCd }).distinct()

        // 조회된 unique 값들의 nm 치환용으로 재호출
        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        // sals-service cust_mst custCd-custNm 맵핑
        val custMap = custResponses.associate { it.custCd to it.custNm }

        // directAcctCd -> directAcctNm, custCd -> custNm
        return patientHsts.map { patientHst ->
            patientHst.copy(
                directAcctNm = custMap[patientHst.directAcctCd],
                custNm = custMap[patientHst.custCd],
            )
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getTestRequestExcelList(
        searchParam: PatientSearchParam,
        auth: AuthenticationAdmin
    ): List<TestRequestExcelResponse> {
        val roleFilteredParam = applyRoleBasedFilter(searchParam, auth)
        val finalSearchParam = enrichSearchParamWithCustCds(roleFilteredParam)
        val rows = patientCustomRepository.findPatientsWithTstItems(finalSearchParam)
        val enriched = enrichExcelRowsWithCustomerInfo(rows)
        val systemCodeMaps = fetchSystemCodeMaps()
        return enriched.map { row ->
            TestRequestExcelResponse(
                tstReqStatCd = row.tstReqStatCd?.let { systemCodeMaps.tstReqStatNameByCd[it] ?: it },
                tstReqDt     = row.tstReqDt,
                tstReqNo     = row.tstReqNo,
                genomeRegNo  = computeGenomeRegNo(row.tstReqDt, row.tstReqNo),
                patNm        = row.patNm,
                directAcctNm = row.directAcctNm,
                custNm       = row.custNm,
                custCd       = row.custCd,
                patBday      = row.patBday,
                hospChartNo  = row.hospChartNo,
                tstCd        = row.tstCd,
                tstNm        = row.tstNm,
                spcmCd       = row.spcmCd
            )
        }
    }

    private suspend fun fetchSystemCodeMaps(): SystemCodeMaps {
        val systemCodes = baseServiceClient.getChildrenSystemCodes(listOf("RQST")) ?: emptyMap()
        val tstReqStatNameByCd = systemCodes["RQST"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        return SystemCodeMaps(tstReqStatNameByCd)
    }

    @Transactional(readOnly = true)
    override suspend fun batchLookupPatients(keys: List<PatientBatchLookupKey>): List<PatientBatchLookupResult> {
        if (keys.isEmpty()) return emptyList()
        val pairs = keys.map { Pair(it.tstReqDt, it.tstReqNo) }
        val patients = patientCustomRepository.findPatientsByTstReqDtAndTstReqNoPairs(pairs)
        return patients.map { PatientBatchLookupResult(it.tstReqDt, it.tstReqNo, it.patientId, it.atchFileGrupId) }
    }

    data class SystemCodeMaps(
        val tstReqStatNameByCd: Map<String, String>
    )

    private suspend fun enrichExcelRowsWithCustomerInfo(
        rows: List<TestRequestExcelInfo>
    ): List<TestRequestExcelInfo> {
        if (rows.isEmpty()) return emptyList()
        val allCustCds = (rows.map { it.directAcctCd } + rows.map { it.custCd }).distinct()
        val custResponses = salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        val custMap = custResponses.associate { it.custCd to it.custNm }
        return rows.map { row ->
            row.copy(
                directAcctNm = custMap[row.directAcctCd],
                custNm       = custMap[row.custCd]
            )
        }
    }
}