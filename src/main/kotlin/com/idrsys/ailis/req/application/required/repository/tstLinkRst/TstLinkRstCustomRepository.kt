package com.idrsys.ailis.req.application.required.repository.tstLinkRst

import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand

interface TstLinkRstCustomRepository {
    suspend fun insert(command: TstLinkRstSaveCommand)
}
