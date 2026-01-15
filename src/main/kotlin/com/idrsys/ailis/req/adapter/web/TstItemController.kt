package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.TstItemListResponse
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/rbs/tst-items")
@Tag(name = "TstItemController", description = "검사항목 Controller")
class TstItemController(
    private val tstItemUseCase: TstItemUseCase
) {

    @GetMapping
    @Operation(summary = "getTstItemPage", description = "접수 검사목록 조회")
    suspend fun getTstItemList(
        @ParameterObject @Parameter(hidden = true) searchParam: TstItemSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<TstItemListResponse> {
        return tstItemUseCase.getTstItemPage(searchParam, pageable)
    }

    @GetMapping("/by-patient")
    @Operation(summary = "getTstItemsByPatient", description = "수진자의 검사항목 조회")
    suspend fun getTstItemsByPatient(
        @RequestParam tstReqDt: LocalDate,
        @RequestParam tstReqNo: Long
    ): List<TstItemResponse> {
        return tstItemUseCase.getTstItemsByPatient(tstReqDt, tstReqNo)
    }

    @DeleteMapping("/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds", description = "의뢰일자, 의뢰번호 검사항목 및 검체 삭제")
    suspend fun deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
        @Valid @RequestBody command: TstItemDeleteCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        tstItemUseCase.deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            command = command,
            worker = auth.adminId
        )
    }

}
