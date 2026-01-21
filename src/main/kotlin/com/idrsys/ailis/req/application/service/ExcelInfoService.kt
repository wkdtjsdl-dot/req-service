package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoSearchParam
import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelProcessUploadCommand
import com.idrsys.ailis.req.application.dto.response.ExcelInfoListResponse
import com.idrsys.ailis.req.application.dto.response.ExcelProcessSummary
import com.idrsys.ailis.req.application.dto.response.ExcelProcessUploadResponse
import com.idrsys.ailis.req.application.dto.response.ExcelReqInfoRowResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelInfoRepository
import com.idrsys.ailis.req.application.required.repository.excelReqInfo.ExcelReqInfoRepository
import com.idrsys.ailis.req.application.usecase.ExcelInfoUseCase
import com.idrsys.ailis.req.domain.model.ExcelInfo
import com.idrsys.ailis.req.domain.model.ExcelReqInfo
import com.idrsys.web.exception.UserDefinedException
import io.r2dbc.postgresql.codec.Json
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class ExcelInfoService(
    private val excelInfoRepository: ExcelInfoRepository,
    private val excelReqInfoRepository: ExcelReqInfoRepository,
    private val salesServiceClient: SalesServicePort,
    private val baseServiceClient: BaseServicePort,
    private val excelParseService: ExcelParseService,
    private val excelTransformService: ExcelTransformService
) : ExcelInfoUseCase {

    override suspend fun getExcelInfoPage(searchParam: ExcelInfoSearchParam, pageable: Pageable): Page<ExcelInfoListResponse> {
        // TODO: Implement after creating ExcelInfoCustomRepository and ExcelInfoMapper
        return PageImpl(emptyList(), pageable, 0)
    }

    @Transactional
    override suspend fun processUpload(
        command: ExcelProcessUploadCommand,
        userId: String
    ): ExcelProcessUploadResponse {
        val now = LocalDateTime.now()

        // 1. 고객 설정 조회 (sales-service)
        val config = salesServiceClient.getInterfaceConfig(command.custCd)
        val fieldInfos = salesServiceClient.getExcelFields(command.custCd).toList()

        // 2. 첨부파일 정보 조회 (base-service)
        val files = baseServiceClient.getAttachedFilesByGroupId(command.atchFileGrupId)
        val fileInfo = files?.firstOrNull()
            ?: throw UserDefinedException("EXC001", "첨부파일을 찾을 수 없습니다.")

        // 3. 파일 다운로드 (base-service)
        val fileBytes = baseServiceClient.downloadFile(fileInfo.attachedFileId!!)

        // 4. 엑셀 파싱 (POI - Dispatchers.IO)
        val excelRows = excelParseService.parseExcel(
            fileBytes,
            fileInfo.fileExtension ?: "xlsx",
            config.headerInclYn,
            config.skipRowCnt
        )

        // 5. ExcelInfo 먼저 저장 → excelInfoId 확보
        val excelInfo = ExcelInfo(
            custCd = command.custCd,
            reqCreateYn = false,
            uploadFileNm = fileInfo.orgFileName,
            uploadFilePath = fileInfo.filePath,
            saveFileNm = fileInfo.fileName,
            uploadDtime = now,
            uploadUserId = userId,
            fileExt = fileInfo.fileExtension ?: "",
            fileSize = fileInfo.fileSize.toInt(),
            atchFileGrupId = command.atchFileGrupId,
            creator = userId,
            createDtime = now,
            updater = userId,
            updateDtime = now
        )
        val savedExcelInfo = excelInfoRepository.save(excelInfo)
        val excelInfoId = savedExcelInfo.excelInfoId!!

        // 6. 행별 변환 → ExcelReqInfo 생성 (excelInfoId 사용)
        var successCount = 0
        var failCount = 0

        val reqInfos = excelRows.map { row ->
            val result = excelTransformService.transform(row, fieldInfos)

            if (result.procStatCd == "VALID_OK") successCount++ else failCount++

            ExcelReqInfo(
                excelInfoId = excelInfoId,
                tstReqDt = LocalDate.now(),
                rowNo = row.rowNo,
                procStatCd = result.procStatCd,
                errMsg = result.errMsg,
                tstReqNo = null,
                payload = Json.of(result.payload),  // String → Json 변환
                creator = userId,
                createDtime = now,
                updater = userId,
                updateDtime = now
            )
        }

        // 7. ExcelReqInfo 배치 저장
        val savedReqInfos = excelReqInfoRepository.saveAll(reqInfos).toList()

        // 8. Response 반환
        return ExcelProcessUploadResponse(
            excelInfoId = excelInfoId,
            summary = ExcelProcessSummary(
                totalRowCount = excelRows.size,
                successRowCount = successCount,
                failRowCount = failCount
            ),
            rows = savedReqInfos.map { info ->
                ExcelReqInfoRowResponse(
                    rowNo = info.rowNo,
                    procStatCd = info.procStatCd,
                    errMsg = info.errMsg,
                    payload = info.getPayloadAsString()
                )
            }
        )
    }
}
