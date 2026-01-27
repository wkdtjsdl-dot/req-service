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

@Service
@Transactional(readOnly = true)
class ExcelReqInfoService(
    private val excelReqInfoCustomRepository: ExcelReqInfoCustomRepository,
    private val excelInfoMapper: ExcelInfoMapper,
    private val reqNoMstRepository: ReqNoMstRepository,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val tstRequestUseCase: TstRequestUseCase,
    private val excelInfoRepository: ExcelInfoRepository
) : ExcelReqInfoUseCase {
    override suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse> {
        // TODO: Implement after creating ExcelReqInfoCustomRepository and ExcelReqInfoMapper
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
        val tstReqDt = LocalDate.now()
        val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, branchBcd)

        // 4. TstRequestSaveCommand 생성 (하드코딩 값 포함)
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
            patGenderCd = command.patGenderCd,
            patBday = command.patBday,
            patAge = command.patAge,
            hospChartNo = command.hospChartNo,
            memo = command.memo,
            reportLanCd = command.reportLanCd,
            mediSbjtNm = command.mediSbjtNm,
            drNm = command.drNm,
            sikRoom = command.sikRoom,
            spcmTakeDtime = command.spcmTakeDtime,
            spcmStatCd = "SPCM_ST_S00",        // 검체상태: 정상
            tstItems = command.tstItems.map { item ->
                TstItemSaveCommand(
                    tstCd = item.tstCd,
                    spcmCd = item.spcmCd
                )
            },
            refItems = command.refItems?.map { ref ->
                RefItemSaveCommand(
                    refCd = ref.refCd,
                    refCont = ref.refCont
                )
            },
            hstCd = "HST_C",                   // 신규 생성
            hstMemo = "엑셀의뢰등록"
        )

        // 5. 의뢰 서비스 호출
        val result = tstRequestUseCase.saveTstRequest(saveCommand, creator)

        // 6. 엑셀 파일 정보 업데이트
        val excelInfo = excelInfoRepository.findById(command.excelInfoId)
            ?: throw IllegalArgumentException("ExcelInfo not found: ${command.excelInfoId}")
        excelInfo.markAsReqCreated(creator)
        excelInfoRepository.save(excelInfo)

        return result
    }
}
