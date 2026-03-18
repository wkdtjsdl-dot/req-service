package com.idrsys.ailis.req.application.service

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.application.dto.request.tstRequest.SpcmSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.payload.SaveRequestByExternalRequestId
import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.*
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.external.TstServicePort
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestCustomRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestHstRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRefCustomRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRepository
import com.idrsys.ailis.req.application.usecase.ExternalRequestTempUseCase
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.domain.enums.RequestStatusEnum
import com.idrsys.ailis.req.domain.model.ExternalReferenceInfo
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import com.idrsys.ailis.req.domain.model.ExternalRequestInfoHst
import com.idrsys.ailis.req.shared.mapper.ExternalRequestInfoMapper
import com.idrsys.web.exception.UserDefinedException
import io.r2dbc.postgresql.codec.Json
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@Service
class ExternalRequestTempService(
    private val externalRequestRepository: ExternalRequestRepository,
    private val externalRequestHstRepository: ExternalRequestHstRepository,
    private val externalRequestCustomRepository: ExternalRequestCustomRepository,
    private val externalRequestRefCustomRepository: ExternalRequestRefCustomRepository,
    private val salesServiceClient: SalesServicePort,
    private val tstServiceClient: TstServicePort,
    private val externalRequestInfoMapper: ExternalRequestInfoMapper,
    private val tstRequestUseCase: TstRequestUseCase,
    private val om: ObjectMapper
) : ExternalRequestTempUseCase {
    override suspend fun getExternalRequestPage(searchParam: ExternalRequestSearchParam, pageable: Pageable): Page<ExternalRequestResponse> {
        val total = externalRequestCustomRepository.countExternalRequestInfos(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val externalRequestInfos = externalRequestCustomRepository.findExternalRequestInfos(searchParam, pageable)
        val enrichedWithCustomer = enrichRequestWithCustomerInfo(externalRequestInfos)
        val enrichedWithTestItem = enrichRequestWithTestItemInfo(enrichedWithCustomer)

        return PageImpl(
            enrichedWithTestItem.map(externalRequestInfoMapper::toListResponse),
            pageable,
            total
        )
    }

    @Transactional
    override suspend fun saveExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse {
        val jsonString = om.writeValueAsString(externalRequest.rawRequest)
        val rawBodyString = Json.of(jsonString)

        val entityToSave = ExternalRequestInfo.create(
            externalRequest.requestCommand,
            rawBodyString,
            externalRequest.userId
        ).apply { setNew() }

        val savedEntity = externalRequestRepository.save(entityToSave)

        val entityHst = ExternalRequestInfoHst.create(
            externalRequest.requestCommand,
            rawBodyString
        )

        externalRequestHstRepository.save(entityHst)

        externalRequest.extensions?.let { extensions ->
            if (extensions.isNotEmpty()) {
                externalRequestRefCustomRepository.saveExtensions(
                    custCd = savedEntity.custCd,
                    custTstReqNo = savedEntity.custTstReqNo,
                    extensions = extensions
                )
            }
        }

        return externalRequestInfoMapper.toInfoResponse(savedEntity)
    }

    @Transactional
    override suspend fun saveAndRegisterExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse {
        val savedTemp = saveExternalRequest(externalRequest)

        val registerResult = saveRequestByExternalRequest(
            SaveRequestByExternalRequestId(apiRequestIds = listOf(savedTemp.apiReqStgId)),
            externalRequest.userId
        )

        return registerResult.first()
    }

    @Transactional
    override suspend fun saveRequestByExternalRequest(stgIds: SaveRequestByExternalRequestId, adminId: String): List<ExternalRequestResponse> {
        val stgEntities = externalRequestCustomRepository.findExternalRequestByIds(stgIds.apiRequestIds)
        if (stgEntities.isEmpty()) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "등록할 데이터를 찾을 수 없습니다.")
        }

        val results = mutableListOf<ExternalRequestResponse>()

        for (stgEntity in stgEntities) {
            if (stgEntity.rgstCd == RequestStatusEnum.COMPLETED.code) {
                results.add(externalRequestInfoMapper.toInfoResponse(stgEntity))
                continue
            }

            val extensions = externalRequestRefCustomRepository.findExtensions(stgEntity.custCd, stgEntity.custTstReqNo)

            val rawJson = stgEntity.rawReqBody?.let {
                if (it is String) om.readTree(it)
                else om.valueToTree(it)
            }

            val saveCommand = TstRequestSaveCommand(
                custCd = stgEntity.custCd,
                directAcctCd = stgEntity.directAcctCd,
                tstReqDt = stgEntity.tstReqDt,
                tstReqNo = stgEntity.tstReqNo,
                tstReqDivCd = "RQDV_NR",
                tstReqStatCd = "RQST_S",
                patNm = stgEntity.patNm,
                patGenderCd = stgEntity.patGenderCd,
                patBday = stgEntity.patBday,
                patAge = stgEntity.patAge,
                hospChartNo = stgEntity.hospChartNo,
                memo = stgEntity.memo,
                reportLanCd = "LG_KO",
                mediSbjtNm = stgEntity.mediSbjtNm,
                drNm = stgEntity.drNm,
                sikRoom = stgEntity.sikRoom,
                spcmTakeDt = stgEntity.spcmTakeDtime?.toLocalDate(),
                spcmCnt = rawJson?.at("/sample/count")?.asInt() ?: 1,
                tstItems = listOf(TstItemSaveCommand(tstCd = stgEntity.tstCd, spcmCd = stgEntity.spcmCd)),
                specimens = listOf(SpcmSaveCommand(
                    spcmNo = 1,
                    spcmCd = stgEntity.spcmCd,
                    spcmStatCd = "SPCM_ST_S00",
                    spcmTakeDt = stgEntity.spcmTakeDtime?.toLocalDate()
                )),
                refItems = extensions.map { RefItemSaveCommand(refCd = it.refCd, refCont = it.refCont) },
                hstCd = "HST_C",
                hstMemo = "연동검사의뢰등록"
            )

            tstRequestUseCase.saveTstRequest(saveCommand, adminId)

            val now = LocalDateTime.now()
            externalRequestCustomRepository.updateRegistrationStatus(
                stgEntity.apiReqStgId!!,
                RequestStatusEnum.COMPLETED.code,
                now
            )

            stgEntity.markAsCompleted(now)
            results.add(externalRequestInfoMapper.toInfoResponse(stgEntity))
        }

        return results
    }

    @Transactional
    override suspend fun updateExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse {
        val info = externalRequestCustomRepository.findExternalRequestData(
            externalRequest.userId,
            externalRequest.requestCommand.custTstCd,
            externalRequest.requestCommand.custTstReqNo
        ) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "수정 대상 의뢰를 찾을 수 없습니다")

        val jsonString = om.writeValueAsString(externalRequest.rawRequest)
        val rawBodyString = Json.of(jsonString)

        info.update(externalRequest.requestCommand, rawBodyString)

        val savedEntity = externalRequestRepository.save(info)

        val entityHst = ExternalRequestInfoHst.create(
            externalRequest.requestCommand.copy(
                apiReqStgId = savedEntity.apiReqStgId,
                createDtime = externalRequest.requestCommand.createDtime ?: savedEntity.createDtime
            ),
            rawBodyString
        )

        externalRequestHstRepository.save(entityHst)

        externalRequestRefCustomRepository.deleteExtensions(savedEntity.custCd, savedEntity.custTstReqNo)

        externalRequest.extensions?.let { extensions ->
            if (extensions.isNotEmpty()) {
                externalRequestRefCustomRepository.saveExtensions(
                    custCd = savedEntity.custCd,
                    custTstReqNo = savedEntity.custTstReqNo,
                    extensions = extensions
                )
            }
        }

        return externalRequestInfoMapper.toInfoResponse(savedEntity)
    }

    @Transactional
    override suspend fun updateAndRegisterExternalRequest(
        externalRequest: SaveExternalRequestWrapper
    ): ExternalRequestResponse {
        val updatedTemp = updateExternalRequest(externalRequest)

        externalRequestCustomRepository.updateRegistrationStatus(
            updatedTemp.apiReqStgId,
            RequestStatusEnum.COMPLETED.code,
            LocalDateTime.now()
        )

        val registerResult = saveRequestByExternalRequest(
            SaveRequestByExternalRequestId(apiRequestIds = listOf(updatedTemp.apiReqStgId)),
            externalRequest.userId
        )

        return registerResult.first()
    }

    @Transactional
    override suspend fun deleteExternalRequest(custCd: String, custTstCd: String, custTstReqNo: String) {
        val info = externalRequestCustomRepository.findExternalRequestDetail(custTstCd, custTstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "삭제 대상 의뢰를 찾을 수 없습니다")

        if (info.rgstCd == RequestStatusEnum.COMPLETED.code) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "의뢰 진행이 되어 삭제 불가한 의뢰입니다. 삭제 필요 시 지놈에 문의 바랍니다.")
        }

        try {
            externalRequestHstRepository.delete(info.apiReqStgId!!)
            externalRequestRefCustomRepository.deleteExtensions(custCd, custTstReqNo)
            val deletedCount = externalRequestCustomRepository.deleteExternalRequestByCustCd(custCd, custTstCd, custTstReqNo)

            if (deletedCount == 0) {
                throw ResponseStatusException(HttpStatus.NOT_FOUND, "삭제할 데이터가 없습니다.")
            }
        } catch (e: Exception) {
            throw UserDefinedException("${e.message}")
        }
    }

    override suspend fun getExternalRequestDetail(custTstCd: String, custTstReqNo: String): RequestResponse {
        val info = externalRequestCustomRepository.findExternalRequestDetail(custTstCd, custTstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "의뢰를 찾을 수 없습니다.")

        val extensions = externalRequestRefCustomRepository.findExtensions(info.custCd, info.custTstReqNo)

        val tstItems = tstServiceClient.findTestItemByTestCode(listOf(info.tstCd))
        val tstNm = tstItems?.firstOrNull()?.tstNm

        return toRequestResponse(info, extensions, tstNm)
    }

    override suspend fun getExternalRequestData(custCd: String, custTstCd: String, custTstReqNo: String): ExternalRequestResponse? {
        val request = externalRequestCustomRepository.findExternalRequestData(custCd, custTstCd, custTstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "의뢰를 찾을 수 없습니다.")

        return externalRequestInfoMapper.toInfoResponse(request)
    }

    override suspend fun getExternalRequestDetailList(searchParam: ApiRequestSearchParam): List<RequestResponse> {
        val infos = externalRequestCustomRepository.findExternalRequestDetailList(searchParam)

        val tstCds = infos.map { it.tstCd }.distinct()
        val tstItems = if (tstCds.isNotEmpty()) {
            tstServiceClient.findTestItemByTestCode(tstCds) ?: emptyList()
        } else {
            emptyList()
        }

        val tstNameMap = tstItems.associateBy { it.tstCd }

        return infos.map { info ->
            val extensions = externalRequestRefCustomRepository.findExtensions(info.custCd, info.custTstReqNo)
            val tstNm = tstNameMap[info.tstCd]?.tstNm
            toRequestResponse(info, extensions, tstNm)
        }
    }

    override suspend fun getExternalRequestByCustCd(custCd: String): Int {
        return externalRequestCustomRepository.countExternalRequestByCustCd(custCd)
    }

    private fun toRequestResponse(
        info: ExternalRequestInfo,
        extensions: List<ExternalReferenceInfo>,
        testName: String? = null
    ): RequestResponse {
        val rawJson = info.rawReqBody?.let {
            if (it is String) om.readTree(it)
            else om.valueToTree(it)
        }

        fun JsonNode?.atPath(path: String) = this?.at(path)?.takeIf { !it.isMissingNode && !it.isNull }

        return RequestResponse(
            id = info.id!!,
            genomePrice = rawJson.atPath("/genome_price")?.asLong(),
            labsPrice = rawJson.atPath("/labs_price")?.asLong(),
            department = info.mediSbjtNm?.takeIf { it.isNotBlank() },
            ward = info.sikRoom?.takeIf { it.isNotBlank() },
            physician = info.drNm?.takeIf { it.isNotBlank() },
            memo = info.memo?.takeIf { it.isNotBlank() },
            createAt = info.createDtime,
            organization = RequestOrganizationResponse(
                serial = info.custCd,
                name = info.custNm,
                registrationNumber = null,
                nursingNumber = null,
                branchCode = null,
                branchName = null,
                employeeId = rawJson.atPath("/organization/employee_id")?.asText()?.takeIf { it.isNotBlank() },
                employeeName = rawJson.atPath("/organization/employee_name")?.asText()?.takeIf { it.isNotBlank() },
                employeePhone = rawJson.atPath("/organization/employee_phone")?.asText()?.takeIf { it.isNotBlank() },
                createAt = null
            ),
            patient = RequestPatientResponse(
                serial = info.hospChartNo,
                name = info.patNm,
                sex = info.patGenderCd?.toGenderCode(),
                birth = info.patBday,
                age = info.patAge
            ),
            service = RequestServiceResponse(
                code = info.tstCd,
                serial = info.custTstCd,
                nameKr = testName?.takeIf { it.isNotBlank() }
            ),
            sample = RequestSampleResponse(
                serial = info.custTstReqNo,
                count = rawJson.atPath("/sample/count")?.asInt(),
                age = rawJson.atPath("/sample/age")?.asInt(),
                samplingOn = info.spcmTakeDtime?.toLocalDate(),
            ),
            extensions = extensions.map {
                RequestExtensionResponse(
                    code = it.refCd,
                    value = it.refCont.takeIf { cont -> cont.isNotBlank() }
                )
            }
        )
    }

    private suspend fun enrichRequestWithCustomerInfo(requestsInfo: List<ExternalRequestListInfo>): List<ExternalRequestListInfo> {
        if (requestsInfo.isEmpty()) return emptyList()

        val allCustCds = (requestsInfo.map { it.directAcctCd } + requestsInfo.map { it.custCd }).distinct()

        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        val custMap = custResponses.associate { it.custCd to it.custNm }

        return requestsInfo.map { requestInfo ->
            requestInfo.copy(
                directAcctNm = custMap[requestInfo.directAcctCd]
            )
        }
    }

    private suspend fun enrichRequestWithTestItemInfo(requestsInfo: List<ExternalRequestListInfo>): List<ExternalRequestListInfo> {
        if (requestsInfo.isEmpty()) return emptyList()

        val allTstCds = requestsInfo.map { it.tstCd }.distinct()

        val tstResponses = if (allTstCds.isNotEmpty()) {
            tstServiceClient.getSpecimensByTstCds(tstCds = allTstCds) ?: emptyList()
        } else {
            emptyList()
        }

        val tstMap = tstResponses.flatMap { response ->
            response.specimens.map { specimen ->
                (response.tstCd to specimen.spcmCd) to specimen.spcmNm
            }
        }.toMap()

        return requestsInfo.map { requestInfo ->
            requestInfo.copy(
                spcmNm = tstMap[requestInfo.tstCd to requestInfo.spcmCd] ?: requestInfo.spcmNm,
            )
        }
    }

    private fun String.toGenderCode(): String =
        when (this) {
            "GD_M" -> "M"
            "GD_F" -> "F"
            else -> this
        }
}
