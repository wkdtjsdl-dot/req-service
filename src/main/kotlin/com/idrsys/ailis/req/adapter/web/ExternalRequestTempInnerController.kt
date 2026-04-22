package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.CustTstReqNoResponse
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.dto.response.RequestResponse
import com.idrsys.ailis.req.application.usecase.ExternalRequestTempUseCase
import com.idrsys.ailis.req.shared.util.parseTstReqDtNo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inner/rbs/api-requests")
@Tag(name = "ExternalRequestTempController", description = "연동 의뢰 임시 저장소 Controller")
class ExternalRequestTempInnerController(
    private val externalRequestTempUseCase: ExternalRequestTempUseCase
) {
    @GetMapping
    @Operation(summary = "getExternalRequestInfoList", description = "연동 의뢰 관리 목록")
    suspend fun getExternalRequestInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExternalRequestSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExternalRequestResponse> {
        return externalRequestTempUseCase.getExternalRequestPage(searchParam, pageable)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "saveExternalRequest", description = "연동 의뢰 저장 및 즉시 실 의뢰 등록")
    suspend fun saveExternalRequest(
        @RequestBody externalRequest: SaveExternalRequestWrapper,
    ): ExternalRequestResponse {
        return externalRequestTempUseCase.saveAndRegisterExternalRequest(externalRequest)
    }

    @PatchMapping
    @Operation(summary = "updateExternalRequest", description = "연동 의뢰 수정 및 즉시 실 의뢰 등록(갱신)")
    suspend fun updateExternalRequest(
        @RequestBody externalRequest: SaveExternalRequestWrapper,
    ): ExternalRequestResponse {
        return externalRequestTempUseCase.updateAndRegisterExternalRequest(externalRequest)
    }

    @DeleteMapping("/{custCd}/{custTstCd}/{custTstReqNo}")
    @Operation(summary = "saveExternalRequest", description = "연동 의뢰 제거")
    suspend fun deleteExternalRequest(
        @PathVariable custCd: String,
        @PathVariable custTstCd: String,
        @PathVariable custTstReqNo: String,
    ) {
        return externalRequestTempUseCase.deleteExternalRequest(custCd, custTstCd, custTstReqNo)
    }

    @GetMapping("/{custCd}/{tstCd}/{custTstReqNo}")
    @Operation(summary = "getExternalRequestDetail", description = "연동 의뢰 단건 조회")
    suspend fun getExternalRequestDetail(
        @PathVariable custCd: String,
        @PathVariable tstCd: String,
        @PathVariable custTstReqNo: String,
    ): RequestResponse {
        return externalRequestTempUseCase.getExternalRequestDetail(custCd, tstCd, custTstReqNo)
    }

    @GetMapping("/ex/{custCd}/{custTstCd}/{custTstReqNo}")
    @Operation(summary = "getExternalRequestData", description = "연동 의뢰 내부 조회")
    suspend fun getExternalRequestData(
        @PathVariable custCd: String,
        @PathVariable custTstCd: String,
        @PathVariable custTstReqNo: String,
    ): ExternalRequestResponse? {
        return externalRequestTempUseCase.getExternalRequestData(custCd, custTstCd, custTstReqNo)
    }

    @GetMapping("/{tstReqDtNo}/{tstCd}/cust-req-no")
    @Operation(summary = "getCustTstReqNo", description = "직거래처 의뢰번호 조회")
    suspend fun getCustTstReqNo(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
    ): CustTstReqNoResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        val result = externalRequestTempUseCase.getCustTstReqNo(tstReqDt, tstReqNo, tstCd)
        return CustTstReqNoResponse(custTstReqNo = result?.first, custTstCd = result?.second, custCd = result?.third)
    }

    @PostMapping("/search")
    @Operation(summary = "getExternalRequestList", description = "연동 의뢰 검색")
    suspend fun getExternalRequestList(
        @RequestBody searchParam: ApiRequestSearchParam,
    ): List<RequestResponse?> {
        return externalRequestTempUseCase.getExternalRequestDetailList(searchParam)
    }

    @GetMapping("/{custCd}")
    @Operation(summary = "getExternalRequestByCustCd", description = "연동 의뢰 거래처 체크")
    suspend fun getExternalRequestByCustCd(
        @PathVariable custCd: String,
    ): Int {
        return externalRequestTempUseCase.getExternalRequestByCustCd(custCd)
    }
}
