package com.idrsys.ailis.req.adapter.repository.tstLinkRst

import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand
import com.idrsys.ailis.req.application.required.repository.tstLinkRst.TstLinkRstCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstLinkRst.TBS_TST_LINK_RST
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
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
}
