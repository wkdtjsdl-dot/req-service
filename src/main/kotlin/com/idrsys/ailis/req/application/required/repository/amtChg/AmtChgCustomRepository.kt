package com.idrsys.ailis.req.application.required.repository.amtChg

import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import org.springframework.data.domain.Pageable

interface AmtChgCustomRepository {
    suspend fun findAmtChgList(searchParam: AmtChgSearchParam, pageable: Pageable): List<AmtChgInfo>
    suspend fun countAmtChgs(searchParam: AmtChgSearchParam): Long
}
