package com.idrsys.ailis.req.adapter.repository.externalRequest

import com.idrsys.ailis.req.adapter.persistence.mapper.toExternalRequestInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toExternalRequestInfoListInfo
import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestCustomRepository
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import com.idrsys.ailis.req.generated.jooq.Tables.RUP_API_REQ_STG
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.awaitOneOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class ExternalRequestInfoCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ExternalRequestCustomRepository {
    override suspend fun findExternalApiRequest(custCd: String, tstReqDt: LocalDate, tstReqNo: Long): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_CD.eq(custCd)
                .and(RUP_API_REQ_STG.TST_REQ_DT.eq(tstReqDt)).and(RUP_API_REQ_STG.TST_REQ_NO.eq(tstReqNo))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findExternalRequestDetail(custTstCd: String, custTstReqNo: String): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_TST_CD.eq(custTstCd).and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo)))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findExternalRequestData(custCd: String, custTstCd: String, custTstReqNo: String): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_TST_CD.eq(custTstCd)
                .and(RUP_API_REQ_STG.CUST_CD.eq(custCd))
                .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo)))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findExternalRequestDetailList(searchParam: ApiRequestSearchParam): List<ExternalRequestInfo> {
        val conditions = mutableListOf<Condition>()
        conditions.add(RUP_API_REQ_STG.TST_REQ_DT.between(searchParam.requestDataFrom, searchParam.requestDataTo))


        searchParam.sample?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(it)) }
        searchParam.service?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_TST_CD.eq(it)) }
        searchParam.organization?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_CD.eq(it)) }
        searchParam.patient?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.HOSP_CHART_NO.eq(it)) }
        searchParam.patient?.name?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.PAT_NM.eq(it)) }

        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countExternalRequestInfos(searchParam: ExternalRequestSearchParam): Long {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RUP_API_REQ_STG)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun countExternalRequestByCustCd(custCd: String): Int {
        val query = dslContext.selectCount()
            .from(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_CD.eq(custCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toInt() }
            .one()
            .awaitSingle()
    }

    override suspend fun findExternalRequestInfos(searchParam: ExternalRequestSearchParam, pageable: Pageable): List<ExternalRequestListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(conditions)
            .orderBy(RUP_API_REQ_STG.TST_REQ_DT.desc(), RUP_API_REQ_STG.TST_REQ_NO.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfoListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun deleteExternalRequestByCustCd(custCd: String, tstCd: String, tstReqNo: String): Int {
        val query = dslContext.deleteFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_CD.eq(custCd)
                .and(RUP_API_REQ_STG.CUST_TST_CD.eq(tstCd))
                .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(tstReqNo))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    private fun applyPaging(
        q: SelectLimitStep<out org.jooq.Record>,
        pageable: Pageable
    ): Query {
        return if (pageable.isUnpaged) {
            q
        } else {
            q.limit(pageable.pageSize).offset(pageable.offset)
        }
    }

    private fun buildConditions(searchParam: ExternalRequestSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        // Keyword search across 4 fields with OR logic
//        searchParam.keyword?.takeIf { it.isNotBlank() }?.let { keyword ->
//            val keywordPattern = "%$keyword%"
//            conds += DSL.or(
//                RUP_LINK_INFO.PATNM.likeIgnoreCase(keywordPattern),
//                RUP_LINK_INFO.REQNO.likeIgnoreCase(keywordPattern),
//                RUP_LINK_INFO.HOSNO.likeIgnoreCase(keywordPattern),
//                RUP_LINK_INFO.BARCODE.likeIgnoreCase(keywordPattern)
//            )
//        }

        return conds
    }
}
