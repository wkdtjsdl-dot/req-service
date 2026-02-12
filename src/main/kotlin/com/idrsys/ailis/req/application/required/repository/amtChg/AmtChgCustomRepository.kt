package com.idrsys.ailis.req.application.required.repository.amtChg

import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import org.springframework.data.domain.Pageable

interface AmtChgCustomRepository {
    suspend fun findAmtChgList(searchParam: AmtChgSearchParam, pageable: Pageable): List<AmtChgInfo>
    suspend fun countAmtChgs(searchParam: AmtChgSearchParam): Long

    /**
     * 결재 요청: LAST_T -> LAST_I 상태 변경 (CAS 적용)
     */
    suspend fun updateToInProgressWithCAS(
        amtChgId: String,
        apprInfoNo: Long,
        currApprSeq: Int,
        apprSubmsEmpNo: String,
        apprLvlCd: String,
        updater: String
    ): Long?

    /**
     * 삭제 (CAS 적용)
     * @param amtChgId 시검/취소 ID
     * @param lastApprStatCd 현재 상태 (LAST_T 또는 LAST_I)
     * @return 삭제된 행 수 (0이면 동시성 충돌)
     */
    suspend fun deleteWithCAS(
        amtChgId: String,
        lastApprStatCd: String
    ): Long?
}
