package com.idrsys.ailis.req.adapter.repository.tstLinkRst

import com.idrsys.ailis.req.application.required.repository.tstLinkRst.TstLinkRstRepository
import com.idrsys.ailis.req.domain.model.TstLinkRst
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface TstLinkRstDataRepository : CoroutineCrudRepository<TstLinkRst, String> {
    suspend fun deleteAllByTstReqDtAndTstReqNoAndTstCd(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)
}

@Repository
class TstLinkRstRepositoryImpl(
    private val tstLinkRstDataRepository: TstLinkRstDataRepository
) : TstLinkRstRepository {

    override suspend fun save(entity: TstLinkRst): TstLinkRst {
        return tstLinkRstDataRepository.save(entity)
    }

    override suspend fun deleteAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) {
        tstLinkRstDataRepository.deleteAllByTstReqDtAndTstReqNoAndTstCd(tstReqDt, tstReqNo, tstCd)
    }
}
