package com.idrsys.ailis.req.adapter.repository.tstLinkRst

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstLinkRstInfo
import com.idrsys.ailis.req.application.dto.query.TstLinkRstInfo
import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSearchParam
import com.idrsys.ailis.req.application.required.repository.tstLinkRst.TstLinkRstCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstLinkRst.TBS_TST_LINK_RST
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.UUID

@Repository
class TstLinkRstCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstLinkRstCustomRepository {

    override suspend fun insert(command: TstLinkRstSaveCommand) {
        val now = LocalDateTime.now()
        val query = dslContext.insertInto(TBS_TST_LINK_RST)
            .set(TBS_TST_LINK_RST.TST_LINK_RST_ID, UUID.randomUUID().toString())
            .set(TBS_TST_LINK_RST.TST_REQ_DT, command.tstReqDt)
            .set(TBS_TST_LINK_RST.TST_REQ_NO, command.tstReqNo)
            .set(TBS_TST_LINK_RST.TST_CD, command.tstCd)
            .set(TBS_TST_LINK_RST.URL, command.url)
            .set(TBS_TST_LINK_RST.FILE_NM, command.fileNm)
            .set(TBS_TST_LINK_RST.FILE_EXT, command.fileExt)
            .set(TBS_TST_LINK_RST.FILE_SIZE, command.fileSize)
            .set(TBS_TST_LINK_RST.CREATOR, command.creator)
            .set(TBS_TST_LINK_RST.CREATE_DTIME, now)
            .set(TBS_TST_LINK_RST.UPDATER, command.creator)
            .set(TBS_TST_LINK_RST.UPDATE_DTIME, now)
            .onConflict(
                TBS_TST_LINK_RST.TST_REQ_DT,
                TBS_TST_LINK_RST.TST_REQ_NO,
                TBS_TST_LINK_RST.TST_CD,
                TBS_TST_LINK_RST.URL
            )
            .doUpdate()
            .set(TBS_TST_LINK_RST.FILE_SIZE, command.fileSize)
            .set(TBS_TST_LINK_RST.UPDATER, command.creator)
            .set(TBS_TST_LINK_RST.UPDATE_DTIME, now)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun findList(searchParam: TstLinkRstSearchParam): List<TstLinkRstInfo> {
        val conditions = mutableListOf<Condition>()
        searchParam.tstReqDt?.let { conditions.add(TBS_TST_LINK_RST.TST_REQ_DT.eq(it)) }
        searchParam.tstReqNo?.let { conditions.add(TBS_TST_LINK_RST.TST_REQ_NO.eq(it)) }
        searchParam.tstCd?.let { conditions.add(TBS_TST_LINK_RST.TST_CD.eq(it)) }

        val query = dslContext.selectFrom(TBS_TST_LINK_RST)
            .where(DSL.and(conditions))
            .orderBy(TBS_TST_LINK_RST.FILE_NM.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        return sql
            .map { row, _ -> row.toTstLinkRstInfo() }
            .all()
            .asFlow()
            .toList()
    }
}
