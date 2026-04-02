package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand

interface TstLinkRstInnerUseCase {
    suspend fun save(command: TstLinkRstSaveCommand)
}
