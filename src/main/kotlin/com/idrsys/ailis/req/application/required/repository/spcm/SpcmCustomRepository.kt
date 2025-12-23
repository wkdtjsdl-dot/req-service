package com.idrsys.ailis.req.application.required.repository.spcm

import com.idrsys.ailis.req.application.dto.query.SpcmInfo
import java.time.LocalDate

interface SpcmCustomRepository {
    suspend fun findSpcmsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<SpcmInfo>
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCd(tstReqDt: LocalDate, tstReqNo: Long, spcmCd: String): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCds(tstReqDt: LocalDate, tstReqNo: Long, spcmCds: List<String>): Int
}
