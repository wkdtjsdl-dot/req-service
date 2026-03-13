package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemAddCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.RefItemResponse
import com.idrsys.ailis.req.application.dto.response.TestRequestExcelResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/api/rbs/requests")
@Tag(name = "Request Controller", description = "의뢰 Controller")
class TstRequestController(
    private val requestUseCase: TstRequestUseCase,
    private val patientUseCase: PatientUseCase,
    private val excelWriter: ReactiveExcelWriter
) {
    @PutMapping
    @Operation(summary = "접수 검사의뢰 저장", description = """
            접수 검사의뢰 저장 (수진자 + 검체 + 검사항목 + 참조항목 + 히스토리)
            - tstReqStatCd, hstCd, hstMemo: 프론트에서 보낸 값
            - 모든 저장 요청에서 히스토리 자동 생성 (RQST_W 제외)
        """
    )
    suspend fun saveTstRequest(
        @Valid @RequestBody command: TstRequestSaveCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstRequestSaveResponse {
        return requestUseCase.saveTstRequest(command, auth.adminId)
    }

    @GetMapping("/validation/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "checkDuplicateRequestCd", description = "의뢰 코드 중복 체크")
    suspend fun checkDuplicateRequestCd(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): Boolean {
        return requestUseCase.isRequestCdExists(tstReqDt, tstReqNo)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "getRequestDetail", description = "접수 검사의뢰 조회")
    suspend fun findTstRequestByTstReqDtAndTstReqNo(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): TstRequestDetailResponse {
        return requestUseCase.findTstRequestByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteTstRequests", description = "접수 검사의뢰 삭제")
    suspend fun deleteTstRequests(
        @RequestBody searchParams: List<TstRequestSearchParam>,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        return requestUseCase.deleteTstRequests(searchParams, auth.adminId)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}/ref-items")
    @Operation(summary = "getRefItems", description = "접수 검사의뢰 참조정보 조회")
    suspend fun findRefItemsByTstReqDtAndTstReqNo(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): List<RefItemResponse> {
        return requestUseCase.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    @PostMapping("/{tstReqDt}/{tstReqNo}/ref-items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "addRefItems", description = "접수 검사의뢰 참조정보 추가/수정")
    suspend fun addRefItems(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
        @Valid @RequestBody command: RefItemAddCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        return requestUseCase.addRefItems(tstReqDt, tstReqNo, command, auth.adminId)
    }

    @GetMapping("/excel")
    @Operation(summary = "downloadTestRequestExcel", description = "검사의뢰 목록 Excel 다운로드 (수진자 × 검사항목)")
    suspend fun downloadTestRequestExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ResponseEntity<Flow<DataBuffer>> {
        val data = patientUseCase.getTestRequestExcelList(searchParam, auth)
        val filename = "검사의뢰목록_${LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}.xlsx"
        val encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(data, TestRequestExcelResponse::class, "검사의뢰목록")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''${encodedFilename}")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }
}