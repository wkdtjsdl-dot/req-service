package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.TstItemListResponse
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import com.idrsys.ailis.req.shared.mapper.TstItemMapper
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = false)
class TstItemService(
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val spcmCustomRepository: SpcmCustomRepository,
    private val tstItemMapper: TstItemMapper
) : TstItemUseCase {
    override suspend fun getTstItemPage(searchParam: TstItemSearchParam, pageable: Pageable): Page<TstItemListResponse> {
        return PageImpl(emptyList(), pageable, 0)
    }

    override suspend fun getTstItemsByPatient(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemResponse> {
        val items = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        return items.map { tstItemMapper.toResponse(it) }
    }

    override suspend fun deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: TstItemDeleteCommand,
        worker: String
    ) {
        // Extract tstCds from command
        val tstCds = command.tstItems.map { it.tstCd }
        // 1. 의뢰일자, 의뢰번호 검사항목 조회
        val allTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

        // 2. 선택한 검사만 취합
        val selectedItems = allTstItems.filter { it.tstCd in tstCds }

        // 3. 유효성 검사
        if (selectedItems.size != tstCds.size) {
            val foundCodes = selectedItems.map { it.tstCd }.toSet()
            val missingCodes = tstCds.filter { it !in foundCodes }
            throw UserDefinedException(
                "NOT_FOUND",
                "Test items not found: ${missingCodes.joinToString(", ")}"
            )
        }

        // 4. 유효성 검사
        val invalidItems = selectedItems.filter { it.tstReqStatCd != "RQST_W" }
        if (invalidItems.isNotEmpty()) {
            val invalidCodes = invalidItems.map { it.tstCd }.joinToString(", ")
            throw UserDefinedException(
                "INVALID_STATUS",
                "Test items with invalid status (must be RQST_W): $invalidCodes"
            )
        }

        // 5. spcmCd distinct
        val uniqueSpcmCds = selectedItems
            .mapNotNull { it.spcmCd }  // Filter out null spcmCd
            .distinct()

        // 6. 검체, 자식테이블, 우선 삭제 , in 절 삭제
        if (uniqueSpcmCds.isNotEmpty()) {
            spcmCustomRepository.deleteByTstReqDtAndTstReqNoAndSpcmCds(tstReqDt, tstReqNo, uniqueSpcmCds)
        }

        // 7. 검사항목 삭제, in 절 삭제
        tstItemCustomRepository.deleteByTstReqDtAndTstReqNoAndTstCds(tstReqDt, tstReqNo, tstCds)
    }

    // --- Unbilled Demand (Inner API) ---
    override fun getUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        return tstItemCustomRepository.findUnbilledDemandSummary(searchParam)
    }
}