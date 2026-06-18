package com.idrsys.ailis.req.adapter.repository.imedFileStg

import com.idrsys.ailis.req.application.required.repository.imedFileStg.ImedFileStgRepository
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
class ImedFileStgRepositoryImpl(
    private val databaseClient: DatabaseClient
) : ImedFileStgRepository {

    override suspend fun upsert(
        stgId: String,
        tstReqDtNo: String,
        transmissionId: String,
        fileTypeCd: String,
        atchGrupId: String,
        creator: String
    ) {
        databaseClient.sql("""
            INSERT INTO tst_scm.imed_file_stg
                (stg_id, tst_req_dt_no, transmission_id, file_type_cd, atch_grup_id, mapped_yn, creator, create_dtime)
            VALUES
                (:stgId, :tstReqDtNo, :transmissionId, :fileTypeCd, :atchGrupId, false, :creator, :createDtime)
            ON CONFLICT (tst_req_dt_no, transmission_id, file_type_cd)
            DO UPDATE SET atch_grup_id = EXCLUDED.atch_grup_id
        """.trimIndent())
            .bind("stgId", stgId)
            .bind("tstReqDtNo", tstReqDtNo)
            .bind("transmissionId", transmissionId)
            .bind("fileTypeCd", fileTypeCd)
            .bind("atchGrupId", atchGrupId)
            .bind("creator", creator)
            .bind("createDtime", LocalDateTime.now())
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }

    override suspend fun updateMappedYn(tstReqDtNo: String, transmissionId: String, mappedYn: Boolean) {
        databaseClient.sql("""
            UPDATE tst_scm.imed_file_stg
            SET mapped_yn = :mappedYn
            WHERE tst_req_dt_no = :tstReqDtNo
              AND transmission_id = :transmissionId
        """.trimIndent())
            .bind("mappedYn", mappedYn)
            .bind("tstReqDtNo", tstReqDtNo)
            .bind("transmissionId", transmissionId)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }
}
