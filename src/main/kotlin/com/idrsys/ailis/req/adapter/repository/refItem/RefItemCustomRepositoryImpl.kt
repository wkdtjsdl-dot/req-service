package com.idrsys.ailis.req.adapter.repository.refItem

import com.idrsys.ailis.req.adapter.persistence.mapper.toRefItemInfo
import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.BbsTstRef.BBS_TST_REF
import com.idrsys.ailis.req.generated.jooq.tables.RbsRefItem.RBS_REF_ITEM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class RefItemCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : RefItemCustomRepository {

    override suspend fun findRefItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<RefItemInfo> {
        val query = dslContext.select(
            RBS_REF_ITEM.asterisk(),
            BBS_TST_REF.REF_NM.`as`("ref_nm")
        )
            .from(RBS_REF_ITEM)
            .innerJoin(BBS_TST_REF).on(RBS_REF_ITEM.REF_CD.eq(BBS_TST_REF.REF_CD))
            .where(RBS_REF_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_REF_ITEM.TST_REQ_NO.eq(tstReqNo))
            .orderBy(RBS_REF_ITEM.REF_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toRefItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_REF_ITEM)
            .where(RBS_REF_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_REF_ITEM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findRefItemsByTstReqDtAndTstReqNoPairs(tstReqDtAndTstReqNoPairs: List<Pair<LocalDate, Long>>): List<RefItemInfo> {
        if (tstReqDtAndTstReqNoPairs.isEmpty()) {
            return emptyList()
        }

        val conditions = tstReqDtAndTstReqNoPairs.map { (dt, no) ->
            RBS_REF_ITEM.TST_REQ_DT.eq(dt).and(RBS_REF_ITEM.TST_REQ_NO.eq(no))
        }

        val query = dslContext.selectFrom(RBS_REF_ITEM)
            .where(DSL.or(conditions))
            .orderBy(RBS_REF_ITEM.TST_REQ_DT.asc(), RBS_REF_ITEM.TST_REQ_NO.asc(), RBS_REF_ITEM.REF_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toRefItemInfo() }
            .all()
            .asFlow()
            .toList()
    }
}
