package com.idrsys.ailis.req.adapter.repository.imedFileStg

import com.idrsys.ailis.req.application.dto.response.ImedFileStgResponse
import com.idrsys.ailis.req.application.required.repository.imedFileStg.ImedFileStgCustomRepository
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class ImedFileStgCustomRepositoryImpl(
    private val databaseClient: DatabaseClient
) : ImedFileStgCustomRepository {

    override suspend fun findBySession(tstReqDtNo: String, transmissionId: String): ImedFileStgResponse? {
        return databaseClient.sql("""
            SELECT stg_id, tst_req_dt_no, transmission_id, file_type_cd, atch_grup_id
            FROM tst_scm.imed_file_stg
            WHERE tst_req_dt_no = :tstReqDtNo
              AND transmission_id = :transmissionId
            LIMIT 1
        """.trimIndent())
            .bind("tstReqDtNo", tstReqDtNo)
            .bind("transmissionId", transmissionId)
            .map { row, _ ->
                ImedFileStgResponse(
                    stgId = row.get("stg_id", String::class.java)!!,
                    tstReqDtNo = row.get("tst_req_dt_no", String::class.java)!!,
                    transmissionId = row.get("transmission_id", String::class.java)!!,
                    fileTypeCd = row.get("file_type_cd", String::class.java)!!,
                    atchGrupId = row.get("atch_grup_id", String::class.java)!!
                )
            }
            .one()
            .awaitSingleOrNull()
    }
}
