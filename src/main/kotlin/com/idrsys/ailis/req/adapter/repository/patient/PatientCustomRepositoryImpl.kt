package com.idrsys.ailis.req.adapter.repository.patient

import com.idrsys.ailis.req.adapter.persistence.mapper.toPatientInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toPatientListInfo
import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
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

    override suspend fun findPatients(
        searchParam: PatientSearchParam,
        pageable: Pageable
    ): List<PatientListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(conditions)
            .orderBy(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findPatientById(patientId: String): PatientInfo? {
        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(RBS_PATIENT.PATIENT_ID.eq(patientId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientInfo() }
            .one()
            .awaitSingleOrNull()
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

    private fun buildConditions(searchParam: PatientSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val startDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.ge(startDate)
        }
        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val endDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.le(endDate)
        }
        searchParam.startTstReqNo?.let {
            conds += RBS_PATIENT.TST_REQ_NO.ge(it)
        }
        searchParam.endTstReqNo?.let {
            conds += RBS_PATIENT.TST_REQ_NO.le(it)
        }
        searchParam.custCd?.takeIf { it.isNotEmpty() }?.let {
            conds += RBS_PATIENT.CUST_CD.eq(it)
        }
        searchParam.custCds.takeIf { it.isNotEmpty() }?.let {
            conds += RBS_PATIENT.CUST_CD.`in`(it)
        }
        searchParam.patNm?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%") }
        return conds
    }
}