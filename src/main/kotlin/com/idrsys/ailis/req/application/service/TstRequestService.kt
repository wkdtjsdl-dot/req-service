package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.adapter.external.SalesServiceClient
import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemUpdateCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.*
import com.idrsys.ailis.req.application.dto.response.RefItemResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemHstRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmHstRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstRepository
import com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnRepository
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.shared.mapper.*
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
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
    private val spcmCustomRepository: SpcmCustomRepository,
    private val patientHstCustomRepository: PatientHstCustomRepository,
    private val tstItemHstCustomRepository: TstItemHstCustomRepository,
    private val spcmHstCustomRepository: SpcmHstCustomRepository,
    private val refItemHstCustomRepository: RefItemHstCustomRepository,
    private val tstTrnCustomRepository: TstTrnCustomRepository,
    private val patientMapper: PatientMapper,
    private val spcmMapper: SpcmMapper,
    private val tstItemMapper: TstItemMapper,
    private val refItemMapper: RefItemMapper,
    private val tstRequestMapper: TstRequestMapper,
    private val salesServiceClient: SalesServiceClient,
    private val patientHstRepository: PatientHstRepository,
    private val tstItemHstRepository: TstItemHstRepository,
    private val spcmHstRepository: SpcmHstRepository,
    private val refItemHstRepository: RefItemHstRepository,
    private val tstTrnRepository: TstTrnRepository,
    private val patientHstMapper: PatientHstMapper,
    private val tstItemHstMapper: TstItemHstMapper,
    private val spcmHstMapper: SpcmHstMapper,
    private val refItemHstMapper: RefItemHstMapper,
    private val tstTrnMapper: TstTrnMapper
) : TstRequestUseCase {

    override suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestSaveResponse {
        val now = LocalDateTime.now()

        // 1. UPSERT Patient
        val tstReqDt: LocalDate = command.tstReqDt
        val tstReqNo: Long = command.tstReqNo
        val tstReqDivCd: String = command.tstReqDivCd
        val tstReqStatCd: String = command.tstReqStatCd
        val hstCd: String = command.hstCd
        val hstMemo: String? = command.hstMemo
        val patientId: String

        val existingPatient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(
            tstReqDt,
            tstReqNo
        )

        if (existingPatient == null) {
            val newPatient = patientMapper.toDomain(command, creator, now)
            val savedPatient = patientRepository.save(newPatient)
            patientId = savedPatient.patientId.toString()
        } else {
            patientId = existingPatient.patientId
            // 기존 수진자 정보 있을 시에는 업데이트
            val patientEntity = patientRepository.findById(existingPatient.patientId)
                ?: throw UserDefinedException("DATA_NOT_FOUND", "Patient entity not found: ${existingPatient.patientId}")

            val updateCommand = PatientUpdateCommand(
                tstReqPathCd = command.tstReqPathCd,
                tstReqDivCd = command.tstReqDivCd,
                tstReqStatCd = command.tstReqStatCd,
                patNm = command.patNm,
                patRrn1 = command.patRrn1,
                patRrn2 = command.patRrn2,
                patGenderCd = command.patGenderCd,
                patBday = command.patBday,
                patAge = command.patAge,
                patEmail = command.patEmail,
                directAcctCd = command.directAcctCd,
                directAcctBar = command.directAcctBar,
                custCd = command.custCd,
                hospChartNo = command.hospChartNo,
                memo = command.memo,
                reportLanCd = command.reportLanCd,
                remark = command.remark,
                reqRegYn = command.reqRegYn,
                agmtRegYn = command.agmtRegYn,
                mediSbjtNm = command.mediSbjtNm,
                drNm = command.drNm,
                sikRoom = command.sikRoom,
                spcmTakeDtime = command.spcmTakeDtime,
                spcmCnt = command.spcmCnt
            )

            patientEntity.update(updateCommand, creator)
            patientRepository.save(patientEntity)
        }

        // 2. 검사항목 (merge update strategy)
        var tstItemsModified = false
        if (!command.tstItems.isNullOrEmpty()) {
            val existingTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            val existingTstCdMap = existingTstItems.associate { it.tstCd to it }
            val newTstCdMap = command.tstItems.associate { it.tstCd to it }

            // 신규 추가 항목
            val tstCdsToInsert = newTstCdMap.keys - existingTstCdMap.keys

            // 기존 항목 중 spcmCd 변경된 항목 UPDATE
            val tstCdsInBoth = existingTstCdMap.keys.intersect(newTstCdMap.keys)
            for (tstCd in tstCdsInBoth) {
                val existingItem = existingTstCdMap[tstCd]!!
                val newCommand = newTstCdMap[tstCd]!!

                // spcmCd 변경 감지
                if (existingItem.spcmCd != newCommand.spcmCd) {
                    tstItemsModified = true

                    // TstItem entity 로드
                    val tstItemEntity = tstItemRepository.findById(existingItem.tstItemId)
                        ?: throw UserDefinedException("DATA_NOT_FOUND", "TstItem not found: ${existingItem.tstItemId}")

                    // UpdateCommand 생성 (기존 값 유지, spcmCd만 변경)
                    val updateCommand = TstItemUpdateCommand(
                        tstReqPathCd = tstItemEntity.tstReqPathCd,
                        tstReqDivCd = tstItemEntity.tstReqDivCd,
                        tstReqStatCd = command.tstReqStatCd,
                        spcmCd = newCommand.spcmCd,
                        emerYn = tstItemEntity.emerYn,
                        retstNum = tstItemEntity.retstNum,
                        tstStat1Cd = tstItemEntity.tstStat1Cd,
                        tstStat2Cd = tstItemEntity.tstStat2Cd,
                        tstRstTypeId = tstItemEntity.tstRstTypeId,
                        insurePrice = tstItemEntity.insurePrice,
                        stndPrice = tstItemEntity.stndPrice,
                        crcyCd = tstItemEntity.crcyCd,
                        demandCharge = tstItemEntity.demandCharge,
                        supval = tstItemEntity.supval,
                        addtax = tstItemEntity.addtax,
                        demandPriceUpdateYn = tstItemEntity.demandPriceUpdateYn,
                        demandPriceUpdateDtime = tstItemEntity.demandPriceUpdateDtime,
                        closingCd = tstItemEntity.closingCd,
                        closingDtime = tstItemEntity.closingDtime,
                        exrtId = tstItemEntity.exrtId,
                        closingDemandCharge = tstItemEntity.closingDemandCharge,
                        closingSupval = tstItemEntity.closingSupval,
                        closingAddtax = tstItemEntity.closingAddtax,
                        chargeChangeCd = tstItemEntity.chargeChangeCd,
                        closingMemo = tstItemEntity.closingMemo,
                        closingUser = tstItemEntity.closingUser
                    )

                    // UPDATE
                    tstItemEntity.update(updateCommand, creator)
                    tstItemRepository.save(tstItemEntity)
                }
            }

            // 수정건 확인 (신규 추가 또는 spcmCd 변경)
            if (tstCdsToInsert.isNotEmpty()) {
                tstItemsModified = true
            }

            // 신규 추가 할 검사 INSERT
            val newTstItems = tstCdsToInsert.map { tstCd ->
                val tstCommand = newTstCdMap[tstCd]!!
                tstItemMapper.toDomain(tstCommand, tstReqDt, tstReqNo, tstReqDivCd, tstReqStatCd, creator, now)
            }
            if (newTstItems.isNotEmpty()) {
                tstItemRepository.saveAll(newTstItems)
            }
        }

        // 3. 검체항목 (검사항목 저장 후 검사항목에 따라 검체항목 delete insert )
        val effectiveSpecimens = if (!command.specimens.isNullOrEmpty()) {
            // 사용자 화면에서는 검사항목에 검체코드만 태워서 보내서 command.specimens를 front에서 받아오지는 않음
            command.specimens
        } else if (tstItemsModified) {
            // 검사항목 수정 시 수정된 버전의 최종버전을 따라 검체항목 재생성
            val finalTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            if (finalTstItems.isNotEmpty()) {
                generateSpecimensFromTstItemsInfo(finalTstItems, command.spcmTakeDtime, command.spcmStatCd)
            } else {
                emptyList()
            }
        } else {
            // 검사항목 변화 없을 시 검체항목 프로세스 스킵
            null
        }

        // 4. Process specimens (delete-insert strategy) - 수정건 있을경우에
        if (effectiveSpecimens != null && effectiveSpecimens.isNotEmpty()) {
            spcmCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

            val newSpcms = effectiveSpecimens.map { spcmCommand ->
                spcmMapper.toDomain(spcmCommand, tstReqDt, tstReqNo, creator, now)
            }
            spcmRepository.saveAll(newSpcms)
        }

        // 5. 참조항목 (delete-insert strategy)
        if (!command.refItems.isNullOrEmpty()) {
            refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

            val refItems = command.refItems.map { cmd ->
                refItemMapper.toDomain(cmd, tstReqDt, tstReqNo, creator, now)
            }
            refItemRepository.saveAll(refItems)
        }

        // 6. 저장 성공 응답 생성
        val savedResponse = TstRequestSaveResponse(patientId = patientId, tstReqDt = tstReqDt, tstReqNo = tstReqNo)

        // RQST_W 제외
        if(tstReqStatCd != "RQST_W") {
            // 7. 히스토리 저장
            saveHistories(tstReqDt, tstReqNo, tstReqStatCd, hstCd, hstMemo, creator, now)
        }

        return savedResponse
    }

    /**
     * 검사항목 조회 결과에 따른 검체항목 자동생성 command.
     * 검사항목에서 unique 검체항목 추출 후 sequential spcmNo, 기본값 insert.
     * 검사항목과 항상 sync 를 맞추기 위해 delete-insert .
     */
    private fun generateSpecimensFromTstItemsInfo(
        tstItems: List<TstItemInfo>,
        spcmTakeDtime: LocalDateTime?,
        spcmStatCd: String
    ): List<SpcmSaveCommand> {
        val uniqueSpcmCds = tstItems
            .mapNotNull { it.spcmCd }
            .distinct()

        return uniqueSpcmCds.mapIndexed { index, spcmCd ->
            SpcmSaveCommand(
                spcmNo = index + 1,
                spcmCd = spcmCd,
                spcmStatCd = spcmStatCd,
                spcmMemo = null,
                spcmTakeDtime = spcmTakeDtime ?: LocalDateTime.now(),
                spcmStrgDtime = spcmTakeDtime ?: LocalDateTime.now(),
                removeYn = false
            )
        }
    }

    /**
     * 의뢰 확정 시 히스토리 저장
     * confirmTstRequest의 히스토리 저장 로직 분리
     */
    private suspend fun saveHistories(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstReqStatCd: String,
        hstCd: String,
        hstMemo: String?,
        worker: String,
        now: LocalDateTime
    ) {
        // 1. Patient entity 조회
        val patientEntity = patientCustomRepository.findPatientEntityByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: throw UserDefinedException("NOT_FOUND", "Patient not found with tstReqDt: $tstReqDt, tstReqNo: $tstReqNo")

        // 2. 검사항목, 검체항목, 참조항목 조회
        val currentTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        val finalSpcms = spcmCustomRepository.findSpcmsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        val finalRefItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

        // 3. Patient 히스토리
        val patientHst = patientHstMapper.toHstDomain(
            patient = patientEntity,
            hstCd = hstCd,
            hstMemo = hstMemo,
            worker = worker,
            workDtime = now
        )
        val savedPatientHst = patientHstRepository.save(patientHst)

        // 4. TstItem 히스토리
        if (currentTstItems.isNotEmpty()) {
            val tstItemHsts = currentTstItems.map { tstItemInfo ->
                tstItemHstMapper.toHstDomainFromInfo(tstItemInfo, hstCd, hstMemo, worker, now)
            }
            tstItemHstRepository.saveAll(tstItemHsts)
        }

        // 5. Spcm 히스토리
        if (finalSpcms.isNotEmpty()) {
            val spcmHsts = finalSpcms.map { spcmInfo ->
                spcmHstMapper.toHstDomainFromInfo(spcmInfo, hstCd, hstMemo, worker, now)
            }
            spcmHstRepository.saveAll(spcmHsts)
        }

        // 6. RefItem 히스토리
        if (finalRefItems.isNotEmpty()) {
            val refItemHsts = finalRefItems.map { refItemInfo ->
                refItemHstMapper.toHstDomainFromInfo(refItemInfo, hstCd, hstMemo, worker, now)
            }
            refItemHstRepository.saveAll(refItemHsts)
        }

        // 7. TstTrn 트랜잭션 기록
        val tstTrn = tstTrnMapper.toDomain(
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqStatCd = tstReqStatCd,
            patientHstId = savedPatientHst.patientHstId
                ?: throw UserDefinedException("DATA_INTEGRITY_ERROR", "PatientHst ID not generated after save"),
            creator = worker,
            now = now
        )
        tstTrnRepository.save(tstTrn)
    }

    // 접수 검사의뢰 , 의뢰일자.의뢰번호 단 건 조회
    @Transactional(readOnly = true)
    override suspend fun findTstRequestByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): TstRequestDetailResponse {
        // 1. 수진자 기본정보
        val patient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            ?: throw UserDefinedException("NOT_FOUND","Patient not found with tstReqDt: $tstReqDt , tstReqNo: $tstReqNo")

        // 2. 고객
        val custResponses = salesServiceClient.getCustList(custCds = listOfNotNull(patient.custCd))
        val custInfo = custResponses?.firstOrNull()
            ?: throw UserDefinedException("NOT_FOUND","Customer not found with custCd: ${patient.custCd}")

        // 3. 영업담당자 from sales-service
        val salsPicList = salesServiceClient.getSalsPicList(custCd = patient.custCd!!)

        // 4. 검사항목 1:N - fetch and map in one expression
        val tstItemsResponse = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(patient.tstReqDt, patient.tstReqNo)
            .takeIf { it.isNotEmpty() }
            ?.map { tstItemMapper.toResponse(it) }


        // 5. 참조항목 1:N - fetch and map in one expression
        val refItemsResponse = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(patient.tstReqDt, patient.tstReqNo)
            .takeIf { it.isNotEmpty() }
            ?.map { refItemMapper.toResponse(it) }

        // 6. 수진자 기본정보 MapStruct
        val tstRequestDetailResponse = tstRequestMapper.toDetailResponse(patient)

        // 7. 기타정보 추가
        return tstRequestDetailResponse.copy(
            // 고객정보 from sales-service
            custNm = custInfo.custNm,
            telNo = custInfo.telNo,
            branchCd = custInfo.branchCd,
            bzoffiCd = custInfo.bzoffiCd,
            // 영업담당자 from sales-service
            salsPics = salsPicList,
            // 검사항목 and 참조항목
            tstItems = tstItemsResponse,
            refItems = refItemsResponse
        )
    }

    // 접수 검사의뢰 일괄 삭제
    override suspend fun deleteTstRequests(searchParams: List<TstRequestSearchParam>, worker: String) {
        // 1. 접수일자, 접수번호 pair
        val pairs = searchParams.map { it.tstReqDt to it.tstReqNo }

        // 2. 벌크 쿼리: 해당되는 수진자 목록
        val patients = patientCustomRepository.findPatientsByTstReqDtAndTstReqNoPairs(pairs)

        // 3. Build map for efficient lookup: (tstReqDt, tstReqNo) -> PatientInfo
        val patientMap = patients.associateBy { it.tstReqDt to it.tstReqNo }

        // 4. Validate all patients (fail-fast)
        val patientsToDelete = mutableListOf<PatientInfo>()
        for (searchParam in searchParams) {
            val key = searchParam.tstReqDt to searchParam.tstReqNo
            val patient = patientMap[key]
                ?: throw UserDefinedException(
                    "NOT_FOUND",
                    "Patient not found with tstReqDt: ${searchParam.tstReqDt}, tstReqNo: ${searchParam.tstReqNo}"
                )

            patientsToDelete.add(patient)
        }

        // 5. 모든 검증 통과 후 삭제 진행 (child tables first to avoid FK constraints)
        for (patient in patientsToDelete) {
            val tstReqDt = patient.tstReqDt
            val tstReqNo = patient.tstReqNo

            // 5a. RQST_W 제외하고 히스토리 관련 작업 필요: history, trn 삭제 (child → parent)
            // 정책 계속 바뀌고 있어서 수정중

            if (patient.tstReqStatCd == "RQST_S") {
                refItemHstCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                spcmHstCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                tstItemHstCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                patientHstCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                tstTrnCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            }

            // 5b. main table 데이터 삭제 (child → parent)
            refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            spcmCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            tstItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            patientRepository.deleteById(patient.patientId)
        }
    }

    // 참조항목 조회 1:N
    override suspend fun findRefItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<RefItemResponse> {
        return refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            .takeIf { it.isNotEmpty() }
            ?.map { refItemMapper.toResponse(it) }
            ?: emptyList()
    }
}
