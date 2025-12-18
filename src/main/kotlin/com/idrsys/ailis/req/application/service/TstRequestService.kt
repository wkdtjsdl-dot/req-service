package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.adapter.external.BaseServiceClient
import com.idrsys.ailis.req.adapter.external.SalesServiceClient
import com.idrsys.ailis.req.adapter.external.TstServiceClient
import com.idrsys.ailis.req.application.dto.request.patient.PatientRegisterCommand
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstReqeustSearchParam
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemRepository
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.shared.mapper.PatientMapper
import com.idrsys.ailis.req.shared.mapper.RefItemMapper
import com.idrsys.ailis.req.shared.mapper.SpcmMapper
import com.idrsys.ailis.req.shared.mapper.TstItemMapper
import com.idrsys.ailis.req.shared.mapper.TstRequestMapper
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class TstRequestService(
    private val patientRepository: PatientRepository,
    private val spcmRepository: SpcmRepository,
    private val tstItemRepository: TstItemRepository,
    private val refItemRepository: RefItemRepository,
    private val patientCustomRepository: PatientCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val refItemCustomRepository: RefItemCustomRepository,
    private val patientMapper: PatientMapper,
    private val spcmMapper: SpcmMapper,
    private val tstItemMapper: TstItemMapper,
    private val refItemMapper: RefItemMapper,
    private val tstRequestMapper: TstRequestMapper,
    private val baseServiceClient: BaseServiceClient,
    private val salesServiceClient: SalesServiceClient,
    private val tstServiceClient: TstServiceClient
) : TstRequestUseCase {

    override suspend fun registerRequest(
        command: PatientRegisterCommand,
        creator: String
    ): TstRequestDetailResponse {
        val now = LocalDateTime.now()

        // 1. Save Patient (generates UUID + composite key)
        val patient = patientMapper.toDomain(command, creator, now)
        val savedPatient = patientRepository.save(patient)

        val tstReqDt = savedPatient.tstReqDt
        val tstReqNo = savedPatient.tstReqNo
        val tstReqDivCd = savedPatient.tstReqDivCd!!

        // 2. Save Specimens (inherit composite key)
        val savedSpcms = command.specimens?.let { spcmCmds ->
            val spcms = spcmCmds.map { cmd ->
                spcmMapper.toDomain(cmd, tstReqDt, tstReqNo, creator, now)
            }
            spcmRepository.saveAll(spcms)
        } ?: emptyList()

        // 3. Save TstItems (inherit composite key)
        val tstItems = command.tstItems?.map { cmd ->
            tstItemMapper.toDomain(cmd, tstReqDt, tstReqNo, tstReqDivCd, creator, now)
        }
        val savedTstItems = tstItems?.let { tstItemRepository.saveAll(it) }

        // 4. Save RefItems (if present)
        val savedRefItems = command.refItems?.let { refCmds ->
            val refItems = refCmds.map { cmd ->
                refItemMapper.toDomain(cmd, tstReqDt, tstReqNo, creator, now)
            }
            refItemRepository.saveAll(refItems)
        } ?: emptyList()

        // 5. Fetch saved patient with full details and return enriched response
        return findRequestByTstReqDtAndTstReqNo(savedPatient.tstReqDt.toString(), savedPatient.tstReqNo)
    }

    @Transactional(readOnly = true)
    override suspend fun findRequests(searchParams: List<TstReqeustSearchParam>): List<TstRequestDetailResponse> {
        // tstReqDt와 tstReqNo가 non-nullable이므로 직접 조회
        return searchParams.map { searchParam ->
            findRequestByTstReqDtAndTstReqNo(searchParam.tstReqDt.toString(), searchParam.tstReqNo)
        }
    }

    @Transactional(readOnly = true)
    override suspend fun findRequestByTstReqDtAndTstReqNo(tstReqDt: String, tstReqNo: Long): TstRequestDetailResponse {
        // 1. 수진자 기본정보
        val patient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: throw UserDefinedException("NOT_FOUND","Patient not found with tstReqDt: $tstReqDt , tstReqNo: $tstReqNo")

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
        val baseResponse = tstRequestMapper.toDetailResponse(patient)

        // 11. Build complete response with external data
        return baseResponse.copy(
            // 고객정보 from sales-service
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
