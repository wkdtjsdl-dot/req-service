package com.idrsys.ailis.req.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.external.TstServicePort
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestCustomRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRepository
import com.idrsys.ailis.req.application.usecase.ExternalRequestTempUseCase
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import com.idrsys.ailis.req.shared.mapper.ExternalRequestInfoMapper
import io.r2dbc.postgresql.codec.Json
import org.jooq.exception.IntegrityConstraintViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class ExternalRequestTempService(
    private val externalRequestRepository: ExternalRequestRepository,
    private val externalRequestCustomRepository: ExternalRequestCustomRepository,
    private val salesServiceClient: SalesServicePort,
    private val tstServiceClient: TstServicePort,
    private val externalRequestInfoMapper: ExternalRequestInfoMapper,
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

    override suspend fun saveExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse {
        val existingRequest = externalRequestCustomRepository.findExternalApiRequest(
            externalRequest.requestCommand.tstReqDt,
            externalRequest.requestCommand.tstReqNo
        )

        if (existingRequest != null) {
            throw IntegrityConstraintViolationException(
                "중복된 의뢰가 있습니다. sample: ${externalRequest.requestCommand.custTstReqNo}, " +
                        "request: ${externalRequest.requestCommand.custTstCd}")
        }

        val jsonString = om.writeValueAsString(externalRequest.rawRequest)
        val rawBodyString = Json.of(jsonString)

        val entityToSave = ExternalRequestInfo.create(
            externalRequest.requestCommand,
            rawBodyString,
            externalRequest.userId
        )

        val savedEntity = externalRequestRepository.save(entityToSave)
        return externalRequestInfoMapper.toInfoResponse(savedEntity)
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
}
