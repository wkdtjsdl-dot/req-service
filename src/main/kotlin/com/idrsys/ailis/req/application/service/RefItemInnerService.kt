package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.response.RefItemInnerResponse
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.usecase.RefItemInnerUseCase
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class RefItemInnerService(
    private val refItemCustomRepository: RefItemCustomRepository
) : RefItemInnerUseCase {

    override suspend fun getRefItemList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<RefItemInnerResponse> {
        return refItemCustomRepository.findRefItemsByKey(tstReqDt, tstReqNo, tstCd)
            .map { RefItemInnerResponse(refCd = it.refCd, refNm = it.refNm, refCont = it.refCont) }
    }
}
