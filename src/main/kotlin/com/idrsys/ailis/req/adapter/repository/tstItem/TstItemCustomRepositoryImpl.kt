package com.idrsys.ailis.req.adapter.repository.tstItem

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstItemInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toUnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class TstItemCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstItemCustomRepository {

    override suspend fun findTstItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemInfo> {
        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .orderBy(RBS_TST_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndTstCd(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String
    ): Int {
        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndTstCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCds: List<String>
    ): Int {
        // Handle empty list edge case
        if (tstCds.isEmpty()) {
            return 0
        }

        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.`in`(tstCds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findTstItemsByTstReqDtAndTstReqNoPairs(tstReqDtAndTstReqNoPairs: List<Pair<LocalDate, Long>>): List<TstItemInfo> {
        if (tstReqDtAndTstReqNoPairs.isEmpty()) {
            return emptyList()
        }

        val conditions = tstReqDtAndTstReqNoPairs.map { (dt, no) ->
            RBS_TST_ITEM.TST_REQ_DT.eq(dt).and(RBS_TST_ITEM.TST_REQ_NO.eq(no))
        }

        val query = dslContext.selectFrom(RBS_TST_ITEM)
            .where(DSL.or(conditions))
            .orderBy(RBS_TST_ITEM.TST_REQ_DT.asc(), RBS_TST_ITEM.TST_REQ_NO.asc(), RBS_TST_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    // --- Unbilled Demand (Inner API) ---
    override fun findUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        val conditions = buildUnbilledDemandConditions(searchParam)

        val query = dslContext.select(
            RBS_PATIENT.CUST_CD.`as`("cust_cd"),
            DSL.inline(null as String?).`as`("cust_nm"),
            DSL.inline(null as String?).`as`("branch_nm"),
            DSL.sum(RBS_TST_ITEM.STND_PRICE).`as`("stnd_price"),
            DSL.sum(RBS_TST_ITEM.SUPVAL).`as`("supval"),
            DSL.sum(RBS_TST_ITEM.ADDTAX).`as`("addtax"),
            DSL.sum(RBS_TST_ITEM.DEMAND_CHARGE).`as`("demand_charge"),
            DSL.count().`as`("request_count")
        )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(conditions)
            .groupBy(RBS_PATIENT.CUST_CD)
            .orderBy(RBS_PATIENT.CUST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .fetch()
            .all()
            .map { row -> row.toUnbilledDemandSummary() }
            .asFlow()
    }

    private fun buildUnbilledDemandConditions(
        searchParam: UnbilledDemandSearchParam
    ): List<Condition> {
        val conditions = mutableListOf<Condition>()

        // Unbilled condition: closingCd = "CLCD_N"
        conditions.add(RBS_TST_ITEM.CLOSING_CD.eq("CLCD_N"))

        // Date range filter
        conditions.add(RBS_TST_ITEM.TST_REQ_DT.between(searchParam.startDt, searchParam.endDt))

        // Customer code filter (optional)
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            conditions.add(RBS_PATIENT.CUST_CD.eq(it))
        }

        return conditions
    }
}
