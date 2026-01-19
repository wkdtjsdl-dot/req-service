package com.idrsys.ailis.req.adapter.repository.spcm

import com.idrsys.ailis.req.adapter.persistence.mapper.toSpcmInfo
import com.idrsys.ailis.req.application.dto.query.SpcmInfo
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.BtsSpcm.BTS_SPCM
import com.idrsys.ailis.req.generated.jooq.tables.RbsSpcm.RBS_SPCM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class SpcmCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : SpcmCustomRepository {

    override suspend fun findSpcmsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<SpcmInfo> {
        val query = dslContext.selectFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))
            .orderBy(RBS_SPCM.SPCM_NO)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toSpcmInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCd(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        spcmCd: String
    ): Int {
        val query = dslContext.deleteFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_SPCM.SPCM_CD.eq(spcmCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        spcmCds: List<String>
    ): Int {
        // Handle empty list edge case
        if (spcmCds.isEmpty()) {
            return 0
        }

        val query = dslContext.deleteFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_SPCM.SPCM_CD.`in`(spcmCds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findRepresentativeSpcmCdByTstCd(tstCd: String): String? {
        val query = dslContext.select(BTS_SPCM.SPCM_CD)
            .from(BTS_SPCM)
            .where(BTS_SPCM.TST_CD.eq(tstCd))
            .and(BTS_SPCM.SORT_ORDER.eq(0))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get("spcm_cd", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }
}
