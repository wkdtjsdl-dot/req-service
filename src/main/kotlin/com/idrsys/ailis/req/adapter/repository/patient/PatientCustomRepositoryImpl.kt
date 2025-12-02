package com.idrsys.ailis.req.adapter.repository.patient

import com.idrsys.ailis.req.adapter.persistence.mapper.*
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.dto.query.*
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.Record
import org.jooq.SelectLimitStep
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class PatientCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : PatientCustomRepository {

    override suspend fun countPatients(searchParam: PatientSearchParam): Long {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RBS_PATIENT)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override fun findPatients(searchParam: PatientSearchParam, pageable: Pageable): Flow<PatientInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(conditions)
            .orderBy(RBS_PATIENT.CREATE_DTIME.desc())
            .let {applyPaging(it, pageable)}

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientInfo() }
            .all()
            .asFlow()
    }

    private fun applyPaging(q: SelectLimitStep<out Record>, pageable: Pageable?): Query {
        if(pageable == null || pageable.isUnpaged) return q
        else return q.limit(pageable.pageSize).offset(pageable.offset)
    }

    private fun buildConditions(searchParam: PatientSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        searchParam.startDt?.takeIf { it.isNotBlank() }?.let {
            val startDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.ge(startDate)
        }
        searchParam.endDt?.takeIf { it.isNotBlank() }?.let {
            val endDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.le(endDate)
        }
        searchParam.patNm?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%") }
        searchParam.hospChartNo?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.HOSP_CHART_NO.likeIgnoreCase("%$it%") }
        return conds
    }
}