package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSearchParam
import com.idrsys.ailis.req.application.dto.response.TstLinkRstResponse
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

    override suspend fun getList(searchParam: TstLinkRstSearchParam): List<TstLinkRstResponse> {
        return tstLinkRstCustomRepository.findList(searchParam).map {
            TstLinkRstResponse(
                tstLinkRstId = it.tstLinkRstId,
                tstReqDt = it.tstReqDt,
                tstReqNo = it.tstReqNo,
                tstCd = it.tstCd,
                url = it.url,
                creator = it.creator,
                createDtime = it.createDtime,
                updater = it.updater,
                updateDtime = it.updateDtime,
                fileNm = it.fileNm,
                fileExt = it.fileExt,
                fileSize = it.fileSize
            )
        }
    }
}
