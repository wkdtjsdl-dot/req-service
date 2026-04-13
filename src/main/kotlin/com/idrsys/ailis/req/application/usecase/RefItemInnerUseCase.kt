package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.response.RefItemInnerResponse
import java.time.LocalDate

interface RefItemInnerUseCase {
    suspend fun getRefItemList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<RefItemInnerResponse>
}
