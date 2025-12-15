package com.idrsys.ailis.req.adapter.repository.refItem

import com.idrsys.ailis.req.adapter.persistence.mapper.toRefItemInfo
import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsRefItem.RBS_REF_ITEM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class RefItemCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : RefItemCustomRepository {

    override suspend fun findRefItemsByPatient(tstReqDt: LocalDate, tstReqNo: Long): List<RefItemInfo> {
        val query = dslContext.selectFrom(RBS_REF_ITEM)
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
}
