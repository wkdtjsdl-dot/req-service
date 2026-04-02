package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand
import com.idrsys.ailis.req.application.required.repository.tstLinkRst.TstLinkRstCustomRepository
import com.idrsys.ailis.req.application.usecase.TstLinkRstInnerUseCase
import org.springframework.stereotype.Service

@Service
class TstLinkRstService(
    private val tstLinkRstCustomRepository: TstLinkRstCustomRepository
) : TstLinkRstInnerUseCase {

    override suspend fun save(command: TstLinkRstSaveCommand) {
        tstLinkRstCustomRepository.insert(command)
    }
}
