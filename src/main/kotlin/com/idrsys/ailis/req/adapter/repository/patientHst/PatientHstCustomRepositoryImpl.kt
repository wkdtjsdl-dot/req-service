package com.idrsys.ailis.req.adapter.repository.patientHst

import com.idrsys.ailis.req.application.required.repository.patientHst.PatientHstCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatientHst.RBS_PATIENT_HST
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class PatientHstCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : PatientHstCustomRepository {

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_PATIENT_HST)
            .where(RBS_PATIENT_HST.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_PATIENT_HST.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }
}
