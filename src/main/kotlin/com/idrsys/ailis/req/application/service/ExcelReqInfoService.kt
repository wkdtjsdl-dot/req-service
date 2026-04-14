package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.req.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelReqInfoCustomRepository
import com.idrsys.ailis.req.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.domain.enums.HstCd
import com.idrsys.ailis.req.application.usecase.ExcelReqInfoUseCase
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.shared.mapper.ExcelInfoMapper
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Service
@Transactional(readOnly = true)
class ExcelReqInfoService(
    private val excelReqInfoCustomRepository: ExcelReqInfoCustomRepository,
    private val excelInfoMapper: ExcelInfoMapper,
    private val reqNoMstRepository: ReqNoMstRepository,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val tstRequestUseCase: TstRequestUseCase,
    private val excelInfoRepository: ExcelInfoRepository,
    private val spcmCustomRepository: SpcmCustomRepository
) : ExcelReqInfoUseCase {
    override suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse> {
        return PageImpl(emptyList(), pageable, 0)
    }

    override fun getFilesByCustCd(custCd: String): Flow<ExcelInfoResponse> {
        return excelReqInfoCustomRepository.findFilesByCustCd(custCd)
            .map { excelInfoMapper.toResponse(it) }
    }

    override suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo> {
        return excelReqInfoCustomRepository.findRowsByExcelInfoId(excelInfoId)
    }

    @Transactional
    override suspend fun registerExcelRequest(
        command: ExcelReqInfoRegisterCommand,
        creator: String
    ): TstRequestSaveResponse {
        // 1. 고객 정보에서 영업소코드 조회
        val custInfo = salesServicePort.getCustList(custCds = listOf(command.custCd))?.firstOrNull()
        val bzoffiCd = custInfo?.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객(${command.custCd})의 영업소코드를 찾을 수 없습니다.")

        // 2. 부서 정보에서 영업소 3자리 코드 조회
        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")

        // 3. 의뢰번호 채번 (영업소별/일자별)
        val tstReqDt = command.tstReqDt ?: LocalDate.now()
        val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, branchBcd)

        // 4. 고객검사코드 → 내부검사코드 변환 및 대표검체코드 조회
        val convertedTstItems = command.tstItems.map { item ->
            // 고객검사코드 → 내부검사코드 변환
            val custTstCd = item.tstCd
            val tstCdResponse = salesServicePort.getTstCdByCustTstCd(command.custCd, custTstCd)
            val internalTstCd = tstCdResponse?.tstCd
                ?: throw UserDefinedException("TST_CD_NOT_FOUND", "고객검사코드($custTstCd)에 매핑된 내부검사코드를 찾을 수 없습니다.")

            // 검체코드: 전달받은 값 사용, 없으면 대표검체코드 조회
            val spcmCd = spcmCustomRepository.findRepresentativeSpcmCdByTstCd(internalTstCd)

            TstItemSaveCommand(
                tstCd = internalTstCd,
                spcmCd = spcmCd
            )
        }

        // 5. 생년월일 파싱 (다양한 형식 지원)
        val patBday = parsePatBday(command.patBday)

        // 6. TstRequestSaveCommand 생성 (하드코딩 값 포함)
        val saveCommand = TstRequestSaveCommand(
            custCd = command.custCd,
            directAcctCd = command.directAcctCd,
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            tstReqPathCd = "RITP_HPEX",       // 의뢰경로: 홈페이지엑셀
            tstReqDivCd = command.tstReqDivCd,
            tstReqStatCd = "RQST_S",           // 확정 상태
            patNm = command.patNm,
            patRrn1 = command.patRrn1,
            patRrn2 = command.patRrn2,
            patGenderCd = command.patGenderCd,
            patBday = patBday,
            patAge = command.patAge,
            patEmail = command.patEmail,
            directAcctBar = command.directAcctBar,
            hospChartNo = command.hospChartNo,
            memo = command.memo,
            reportLanCd = command.reportLanCd,
            mediSbjtNm = command.mediSbjtNm,
            drNm = command.drNm,
            sikRoom = command.sikRoom,
            spcmTakeDt = parseSpcmTakeDt(command.spcmTakeDt),
            spcmStatCd = "SPCM_ST_S00",        // 검체상태: 정상
            tstItems = convertedTstItems,
            refItems = command.refItems?.map { ref ->
                RefItemSaveCommand(
                    refCd = ref.refCd,
                    refCont = ref.refCont
                )
            },
            hstCd = HstCd.CREATE.code,
            hstMemo = "엑셀의뢰등록"
        )

        // 7. 의뢰 서비스 호출
        val result = tstRequestUseCase.saveTstRequest(saveCommand, creator)

        // 8. 엑셀 파일 정보 업데이트
        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw IllegalArgumentException("ExcelInfo not found: ${command.excelInfoId}")
        excelInfo.markAsReqCreated(creator)
        excelInfoRepository.save(excelInfo)

        return result
    }

    companion object {
        // 지원하는 날짜 형식들
        private val DATE_FORMATTERS = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE,                          // YYYY-MM-DD
            DateTimeFormatter.ofPattern("yyyy.MM.dd"),                 // YYYY.MM.DD
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),                 // YYYY/MM/DD
            DateTimeFormatter.BASIC_ISO_DATE                           // YYYYMMDD
        )
    }

    /**
     * 검체채취일시 문자열을 LocalDate로 파싱
     * 지원 형식: YYYYMMDD, YYYY-MM-DD, YYYY-MM-DDTHH:mm:ss (앞 10자만 사용)
     */
    private fun parseSpcmTakeDt(raw: String?): LocalDate? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        // YYYYMMDD (8자리 숫자)
        if (trimmed.length == 8 && trimmed.all { it.isDigit() }) {
            return runCatching { LocalDate.parse(trimmed, DateTimeFormatter.BASIC_ISO_DATE) }.getOrNull()
        }
        // ISO DateTime or YYYY-MM-DD → 앞 10자리 사용
        return runCatching { LocalDate.parse(trimmed.take(10)) }.getOrNull()
    }

    /**
     * 생년월일 문자열을 LocalDate로 파싱
     */
    private fun parsePatBday(raw: String?): LocalDate? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()

        // 6자리: YYMMDD → YYYYMMDD
        if (trimmed.length == 6 && trimmed.all { it.isDigit() }) {
            return try {
                val yy = trimmed.substring(0, 2).toInt()
                val prefix = if (yy <= 30) "20" else "19"
                LocalDate.parse("$prefix$trimmed", DateTimeFormatter.BASIC_ISO_DATE)
            } catch (e: DateTimeParseException) {
                throw UserDefinedException("INVALID_PAT_BDAY", "생년월일 형식이 올바르지 않습니다: $raw")
            }
        }

        // 8자리 숫자: YYYYMMDD
        if (trimmed.length == 8 && trimmed.all { it.isDigit() }) {
            return try {
                LocalDate.parse(trimmed, DateTimeFormatter.BASIC_ISO_DATE)
            } catch (e: DateTimeParseException) {
                throw UserDefinedException("INVALID_PAT_BDAY", "생년월일 형식이 올바르지 않습니다: $raw")
            }
        }

        // 여러 형식 시도 (YYYY-MM-DD, YYYY.MM.DD, YYYY/MM/DD)
        for (formatter in DATE_FORMATTERS) {
            try {
                return LocalDate.parse(trimmed, formatter)
            } catch (e: DateTimeParseException) {
                // 다음 형식 시도
            }
        }

        throw UserDefinedException("INVALID_PAT_BDAY", "생년월일 형식이 올바르지 않습니다: $raw")
    }
}
