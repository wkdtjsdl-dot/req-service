package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.response.RefItemInnerResponse
import com.idrsys.ailis.req.application.usecase.RefItemInnerUseCase
import com.idrsys.ailis.req.shared.util.parseTstReqDtNo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/rbs/ref-items")
@Tag(name = "RefItemInnerController", description = "참고치 Inner API Controller")
class RefItemInnerController(
    private val refItemInnerUseCase: RefItemInnerUseCase
) {

    @Operation(summary = "참고치 목록 조회 (검사명 포함)")
    @GetMapping("/{tstReqDtNo}/{tstCd}")
    suspend fun getRefItemList(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ): List<RefItemInnerResponse> {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return refItemInnerUseCase.getRefItemList(tstReqDt, tstReqNo, tstCd)
    }
}
