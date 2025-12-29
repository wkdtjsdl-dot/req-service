package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.adapter.external.BaseServiceClient
import com.idrsys.ailis.req.adapter.external.SalesServiceClient
import com.idrsys.ailis.req.adapter.external.TstServiceClient
import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemUpdateCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.SpcmSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestConfirmCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.required.repository.patientHst.PatientHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.application.required.repository.refItemHst.RefItemHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmRepository
import com.idrsys.ailis.req.application.required.repository.spcmHst.SpcmHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemRepository
import com.idrsys.ailis.req.application.required.repository.tstItemHst.TstItemHstCustomRepository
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
    private val patientMapper: PatientMapper,
    private val spcmMapper: SpcmMapper,
    private val tstItemMapper: TstItemMapper,
    private val refItemMapper: RefItemMapper,
    private val tstRequestMapper: TstRequestMapper,
    private val baseServiceClient: BaseServiceClient,
    private val salesServiceClient: SalesServiceClient,
    private val tstServiceClient: TstServiceClient,
    private val patientHstRepository: com.idrsys.ailis.req.application.required.repository.patientHst.PatientHstRepository,
    private val tstItemHstRepository: com.idrsys.ailis.req.application.required.repository.tstItemHst.TstItemHstRepository,
    private val spcmHstRepository: com.idrsys.ailis.req.application.required.repository.spcmHst.SpcmHstRepository,
    private val refItemHstRepository: com.idrsys.ailis.req.application.required.repository.refItemHst.RefItemHstRepository,
    private val tstTrnRepository: com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnRepository,
    private val patientHstMapper: PatientHstMapper,
    private val tstItemHstMapper: TstItemHstMapper,
    private val spcmHstMapper: SpcmHstMapper,
    private val refItemHstMapper: RefItemHstMapper,
    private val tstTrnMapper: TstTrnMapper
) : TstRequestUseCase {

    override suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestDetailResponse {
        val now = LocalDateTime.now()

        // 1. UPSERT Patient
        val tstReqDt: LocalDate
        val tstReqNo: Long
        val tstReqDivCd: String

        val existingPatient = patientCustomRepository.findPatientByTstReqDtAndTstReqNo(
            command.tstReqDt,
            command.tstReqNo
        )

        if (existingPatient == null) {
            val newPatient = patientMapper.toDomain(command, creator, now)
            val savedPatient = patientRepository.save(newPatient)
            tstReqDt = savedPatient.tstReqDt
            tstReqNo = savedPatient.tstReqNo
            tstReqDivCd = savedPatient.tstReqDivCd!!
        } else {
            // 기존 수진자 정보 있을 시에는 업데이트
            val patientEntity = patientRepository.findById(existingPatient.patientId)
                ?: throw UserDefinedException("DATA_NOT_FOUND", "Patient entity not found: ${existingPatient.patientId}")

            val updateCommand = PatientUpdateCommand(
                tstReqPathCd = command.tstReqPathCd,
                tstReqDivCd = command.tstReqDivCd,
                tstReqStatCd = patientEntity.tstReqStatCd,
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

            tstReqDt = existingPatient.tstReqDt
            tstReqNo = existingPatient.tstReqNo
            tstReqDivCd = existingPatient.tstReqDivCd!!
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
                        tstReqStatCd = tstItemEntity.tstReqStatCd,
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
                tstItemMapper.toDomain(tstCommand, tstReqDt, tstReqNo, tstReqDivCd, creator, now)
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
                generateSpecimensFromTstItemsInfo(finalTstItems, command.spcmTakeDtime)
            } else {
                emptyList()
            }
        } else {
            // 검사항목 변화 없을 시 검체항목 프로세스 스킵
            null
        }

        // 4a. 사전 검증: check count matches ,작업 할 검체건과 front 에서 받는 검체수 확인
        if (effectiveSpecimens != null && effectiveSpecimens.isNotEmpty() && command.spcmCnt != null) {
            if (effectiveSpecimens.size != command.spcmCnt) {
                throw UserDefinedException(
                    "VALIDATION_ERROR",
                    "Specimen count mismatch: expected ${command.spcmCnt}, but got ${effectiveSpecimens.size} unique specimen codes"
                )
            }
        }

        // 4b. Process specimens (delete-insert strategy) - 수정건 있을경우에
        if (effectiveSpecimens != null && effectiveSpecimens.isNotEmpty()) {
            spcmCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

            val newSpcms = effectiveSpecimens.map { spcmCommand ->
                spcmMapper.toDomain(spcmCommand, tstReqDt, tstReqNo, creator, now)
            }
            spcmRepository.saveAll(newSpcms)

            // 4c. 사후 검증: 최종 결과값과 front에서 받은 검체건 수 매칭
            if (command.spcmCnt != null && command.spcmCnt > 0) {
                val finalSpcmCount = spcmCustomRepository.findSpcmsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo).size
                if (finalSpcmCount != command.spcmCnt) {
                    throw UserDefinedException(
                        "DATA_INTEGRITY_ERROR",
                        "Specimen count mismatch after save: expected ${command.spcmCnt}, but database has $finalSpcmCount specimens"
                    )
                }
            }
        }

        // 5. 참조항목 (delete-insert strategy)
        if (!command.refItems.isNullOrEmpty()) {
            refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

            val refItems = command.refItems.map { cmd ->
                refItemMapper.toDomain(cmd, tstReqDt, tstReqNo, creator, now)
            }
            refItemRepository.saveAll(refItems)
        }

        // 6. 저장된 의뢰정보 return
        return findTstRequestByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    /**
     * 검사항목 조회 결과에 따른 검체항목 자동생성 command.
     * 검사항목에서 unique 검체항목 추출 후 sequential spcmNo, 기본값 insert.
     * 검사항목과 항상 sync 를 맞추기 위해 delete-insert .
     */
    private fun generateSpecimensFromTstItemsInfo(
        tstItems: List<TstItemInfo>,
        spcmTakeDtime: LocalDateTime?
    ): List<SpcmSaveCommand> {
        val uniqueSpcmCds = tstItems
            .mapNotNull { it.spcmCd }
            .distinct()

        return uniqueSpcmCds.mapIndexed { index, spcmCd ->
            SpcmSaveCommand(
                spcmNo = index + 1,
                spcmCd = spcmCd,
                spcmStatCd = "SPCM_ST_S00",// SPCM_ST   SPCM_ST_S00 정상
                spcmMemo = null,
                spcmTakeDtime = spcmTakeDtime ?: LocalDateTime.now(),
                spcmStrgDtime = spcmTakeDtime ?: LocalDateTime.now(),
                removeYn = false
            )
        }
    }

    override suspend fun confirmTstRequest(
        command: TstRequestConfirmCommand,
        updater: String
    ): TstRequestDetailResponse {
        val now = LocalDateTime.now()

        // 1. 의뢰일자, 의뢰번호 command 추출
        val tstReqDt = command.tstReqDt
        val tstReqNo = command.tstReqNo

        // 2. Map ConfirmCommands → SaveCommands save logic 재사용 위해서 save로 copy
        // Note: specimens는 null로 전달하여 saveTstRequest에서 tstItems 기반으로 자동생성되도록 함
        val saveCommand = TstRequestSaveCommand(
            custCd = command.custCd,
            directAcctCd = command.directAcctCd,
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqDivCd = command.tstReqDivCd,
            tstReqPathCd = command.tstReqPathCd,
            patNm = command.patNm,
            patRrn1 = command.patRrn1,
            patRrn2 = command.patRrn2,
            patGenderCd = command.patGenderCd,
            patBday = command.patBday,
            patAge = command.patAge,
            patEmail = command.patEmail,
            directAcctBar = command.directAcctBar,
            hospChartNo = command.hospChartNo,
            memo = command.memo,
            reportLanCd = command.reportLanCd,
            remark = command.remark,
            reqRegYn = command.reqRegYn ?: false,
            agmtRegYn = command.agmtRegYn ?: false,
            mediSbjtNm = command.mediSbjtNm,
            drNm = command.drNm,
            sikRoom = command.sikRoom,
            spcmTakeDtime = command.spcmTakeDtime,
            spcmCnt = command.spcmCnt,
            tstItems = command.tstItems.map { confirmCmd ->
                TstItemSaveCommand(
                    tstCd = confirmCmd.tstCd,
                    spcmCd = confirmCmd.spcmCd
                )
            },
            specimens = null,  // Always auto-generate from tstItems during confirm
            refItems = command.refItems?.map { confirmCmd ->
                RefItemSaveCommand(
                    refCd = confirmCmd.refCd,
                    refCont = confirmCmd.refCont
                )
            }
        )
        val savedResponse = saveTstRequest(saveCommand, updater)

        // 3. patientId 추출 from saved response
        val patientId = savedResponse.patientId
            ?: throw UserDefinedException("DATA_NOT_FOUND", "Patient ID not found in saved response")

        // 4. patientEntity 조회후 S 상태값으로 수정
        val patientEntity = patientRepository.findById(patientId)
            ?: throw UserDefinedException("DATA_NOT_FOUND", "Patient entity not found: $patientId")

        val statusUpdateCommand = PatientUpdateCommand(
            tstReqPathCd = patientEntity.tstReqPathCd,
            tstReqDivCd = patientEntity.tstReqDivCd,
            tstReqStatCd = "RQST_S",  // KEY CHANGE
            patNm = patientEntity.patNm,
            patRrn1 = patientEntity.patRrn1,
            patRrn2 = patientEntity.patRrn2,
            patGenderCd = patientEntity.patGenderCd,
            patBday = patientEntity.patBday,
            patAge = patientEntity.patAge,
            patEmail = patientEntity.patEmail,
            directAcctCd = patientEntity.directAcctCd,
            directAcctBar = patientEntity.directAcctBar,
            custCd = patientEntity.custCd,
            hospChartNo = patientEntity.hospChartNo,
            memo = patientEntity.memo,
            reportLanCd = patientEntity.reportLanCd,
            remark = patientEntity.remark,
            reqRegYn = patientEntity.reqRegYn,
            agmtRegYn = patientEntity.agmtRegYn,
            mediSbjtNm = patientEntity.mediSbjtNm,
            drNm = patientEntity.drNm,
            sikRoom = patientEntity.sikRoom,
            spcmTakeDtime = patientEntity.spcmTakeDtime,
            spcmCnt = patientEntity.spcmCnt
        )
        patientEntity.update(statusUpdateCommand, updater)
        patientRepository.save(patientEntity)
        // S 상태값 업데이트 후 히스토리 insert 재사용

        // 5. tstItem 조회 후 상태값 업데이트 후 patient와 같이 히스토리 재사용
        val currentTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        val tstItemEntities = mutableListOf<com.idrsys.ailis.req.domain.model.TstItem>()

        for (tstItemInfo in currentTstItems) {
            val tstItemEntity = tstItemRepository.findById(tstItemInfo.tstItemId)!!
            val tstItemStatusUpdateCommand = TstItemUpdateCommand(
                tstReqPathCd = tstItemEntity.tstReqPathCd,
                tstReqDivCd = tstItemEntity.tstReqDivCd,
                tstReqStatCd = "RQST_S",  // Update status to confirmed
                spcmCd = tstItemEntity.spcmCd,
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
            tstItemEntity.update(tstItemStatusUpdateCommand, updater)
            tstItemRepository.save(tstItemEntity)
            tstItemEntities.add(tstItemEntity)
        }

        // 6. 히스토리용 최종버전 조회
        val finalSpcms = spcmCustomRepository.findSpcmsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        val finalRefItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

        // 7. 환자 히스토리
        val patientHst = patientHstMapper.toHstDomain(
            patient = patientEntity,
            hstCd = "HST_C",
            hstMemo = "confirmed",
            worker = updater,
            workDtime = now
        )
        val savedPatientHst = patientHstRepository.save(patientHst)

        // 8. 검사 히스토리
        if (tstItemEntities.isNotEmpty()) {
            val tstItemHsts = tstItemEntities.map { entity ->
                tstItemHstMapper.toHstDomain(entity, "HST_C", "confirmed", updater, now)
            }
            tstItemHstRepository.saveAll(tstItemHsts)
        }

        // 9. 검체 히스토리
        if (finalSpcms.isNotEmpty()) {
            val spcmHsts = finalSpcms.map { spcmInfo ->
                spcmHstMapper.toHstDomainFromInfo(spcmInfo, "HST_C", "confirmed", updater, now)
            }
            spcmHstRepository.saveAll(spcmHsts)
        }

        // 10. 참조 히스토리
        if (finalRefItems.isNotEmpty()) {
            val refItemHsts = finalRefItems.map { refItemInfo ->
                refItemHstMapper.toHstDomainFromInfo(refItemInfo, "HST_C", "confirmed", updater, now)
            }
            refItemHstRepository.saveAll(refItemHsts)
        }

        // 11. 의뢰상태 트랜잭션
        val tstTrn = tstTrnMapper.toDomain(
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqStatCd = "RQST_S",
            patientHstId = savedPatientHst.patientHstId
                ?: throw UserDefinedException("DATA_INTEGRITY_ERROR", "PatientHst ID not generated after save"),
            creator = updater,
            now = now
        )
        tstTrnRepository.save(tstTrn)

        // 12. tstRequest detail return
        return findTstRequestByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    // 접수 검사의뢰 리스트 조회 도메인별 벌크 in 절
    @Transactional(readOnly = true)
    override suspend fun findTstRequests(searchParams: List<TstRequestSearchParam>): List<TstRequestDetailResponse> {
        if (searchParams.isEmpty()) {
            return emptyList()
        }

        val requestPairs = searchParams.map { it.tstReqDt to it.tstReqNo }

        // 1. 환자 in 절
        val patients = patientCustomRepository.findPatientsByTstReqDtAndTstReqNoPairs(requestPairs)
        val patientMap = patients.associateBy { it.tstReqDt to it.tstReqNo }

        // 2. 검사항목 in 절
        val tstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNoPairs(requestPairs)
        val tstItemsMap = tstItems.groupBy { it.tstReqDt to it.tstReqNo }

        // 3. 참조항목 in 절
        val refItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNoPairs(requestPairs)
        val refItemsMap = refItems.groupBy { it.tstReqDt to it.tstReqNo }

        // 4. sales-service cust 정보
        val uniqueCustCds = patients.mapNotNull { it.custCd }.distinct()
        val custResponses = if (uniqueCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = uniqueCustCds)
        } else {
            emptyList()
        }
        val custInfoMap = custResponses?.associateBy { it.custCd } ?: emptyMap()

        // 5. sales-service salsPic 정보
        val salsPicList = if (uniqueCustCds.isNotEmpty()) {
            salesServiceClient.getSalsPicList(custCds = uniqueCustCds) ?: emptyList()
        } else {
            emptyList()
        }
        val salsPicMap = salsPicList.groupBy { it.custCd } // 고객별 group by


        // 6. tst-service 검사명 치환용 unique tstCds 취합
        val uniqueTstCds = tstItems.map { it.tstCd }.distinct()
        val tstNmMap = if (uniqueTstCds.isNotEmpty()) {
            tstServiceClient.findTestItemByTestCode(uniqueTstCds)
                ?.associate { it.tstCd to it.tstNm }
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // 7. tst-service 참조명 치환용 unique refCds 취합
        val uniqueRefItemCds = refItems.map { it.refCd }.distinct()
        val refNmMap = if (uniqueRefItemCds.isNotEmpty()) {
            tstServiceClient.findRefItemByRefItemCode(uniqueRefItemCds)
                ?.associate { it.refCd to it.refNm }
                ?: emptyMap()
        } else {
            emptyMap()
        }

        return searchParams.map { searchParam ->
            val patient = patientMap[searchParam.tstReqDt to searchParam.tstReqNo]
                ?: throw UserDefinedException("NOT_FOUND", "Patient not found with tstReqDt: ${searchParam.tstReqDt} , tstReqNo: ${searchParam.tstReqNo}")

            val custInfo = custInfoMap[patient.custCd]
                ?: throw UserDefinedException("NOT_FOUND", "Customer not found with custCd: ${patient.custCd}")

            val currentSalsPics = patient.custCd?.let { salsPicMap[it] } ?: emptyList()


            val currentTstItems = tstItemsMap[patient.tstReqDt to patient.tstReqNo] ?: emptyList()
            val enrichedTstItems = if (currentTstItems.isEmpty()) {
                null
            } else {
                currentTstItems.map { tstItem ->
                    tstItemMapper.toResponse(tstItem, tstNmMap[tstItem.tstCd] ?: "")
                }
            }

            val currentRefItems = refItemsMap[patient.tstReqDt to patient.tstReqNo] ?: emptyList()
            val enrichedRefItems = if (currentRefItems.isEmpty()) {
                null
            } else {
                currentRefItems.map { refItem ->
                    refItemMapper.toResponse(refItem, refNmMap[refItem.refCd] ?: "")
                }
            }

            val baseResponse = tstRequestMapper.toDetailResponse(patient)

            baseResponse.copy(
                custNm = custInfo.custNm,
                telNo = custInfo.telNo,
                branchCd = custInfo.branchCd,
                bzoffiCd = custInfo.bzoffiCd,
                salsPics = currentSalsPics,
                tstItems = enrichedTstItems,
                refItems = enrichedRefItems
            )
        }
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

        // 4. 검사항목 1:N
        val tstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(patient.tstReqDt, patient.tstReqNo)

        // 5. 참조항목 1:N
        val refItems = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(patient.tstReqDt, patient.tstReqNo)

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

            // 삭제 자체는 다른 상황에서도 사용 할 수 있게 열어두고 프론트로 제어
//            if (patient.tstReqStatCd != null && patient.tstReqStatCd != "RQST_W") {
//                throw UserDefinedException(
//                    "INVALID_STATUS",
//                    "Please contact your system administrator."
//                )
//            }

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
            }

            // 5b. main table 데이터 삭제 (child → parent)
            refItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            spcmCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            tstItemCustomRepository.deleteByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            patientRepository.deleteById(patient.patientId)
        }
    }
}
