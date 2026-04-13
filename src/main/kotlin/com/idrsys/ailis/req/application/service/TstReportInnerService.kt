package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import com.idrsys.ailis.req.application.dto.query.TstSubRstInfo
import com.idrsys.ailis.req.application.dto.response.TstSubRstItemResponse
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportAttachmentPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportReplaceCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportResultTextPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstReportResponse
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportInnerRepository
import com.idrsys.ailis.req.application.required.repository.tstReport.TstSubRstInnerRepository
import com.idrsys.ailis.req.application.usecase.TstReportInnerUseCase
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = false)
class TstReportInnerService(
    private val tstReportInnerRepository: TstReportInnerRepository,
    private val tstSubRstInnerRepository: TstSubRstInnerRepository
) : TstReportInnerUseCase {

    @Transactional(readOnly = true)
    override suspend fun getReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstReportResponse? {
        val info = tstReportInnerRepository.findByKey(tstReqDt, tstReqNo, tstCd) ?: return null
        val subResults = tstSubRstInnerRepository.findAllByKey(tstReqDt, tstReqNo, tstCd)
        return info.toResponse(subResults)
    }

    override suspend fun upsertReport(command: TstReportUpsertCommand): TstReportResponse {
        val report = tstReportInnerRepository.upsert(command)
        command.subResults?.let { items ->
            if (items.isNotEmpty()) {
                val (genomeItems, normalItems) = items.partition { it.tstSubCd.startsWith("GENOME") }
                if (normalItems.isNotEmpty()) {
                    val invalidSubCds = tstSubRstInnerRepository.findInvalidSubCds(
                        tstCd = command.tstCd,
                        tstSubCds = normalItems.map { it.tstSubCd }
                    )
                    if (invalidSubCds.isNotEmpty()) {
                        throw UserDefinedException("INVALID_SUB_CD", "유효하지 않은 부속검사코드: ${invalidSubCds.joinToString(", ")}")
                    }
                }
                tstSubRstInnerRepository.upsertAll(
                    tstReqDt = command.tstReqDt,
                    tstReqNo = command.tstReqNo,
                    tstCd = command.tstCd,
                    items = items,
                    updater = command.updater
                )
            }
        }
        return report.toResponse(emptyList())
    }

    override suspend fun replaceReport(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportReplaceCommand
    ): TstReportResponse {
        return tstReportInnerRepository.replace(tstReqDt, tstReqNo, tstCd, command).toResponse(emptyList())
    }

    override suspend fun patchAttachment(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportAttachmentPatchCommand
    ) {
        val updated = tstReportInnerRepository.patchAttachment(tstReqDt, tstReqNo, tstCd, command)
        if (updated == 0) throw UserDefinedException("NOT_FOUND", "TstReport not found: $tstReqDt/$tstReqNo/$tstCd")
    }

    override suspend fun patchResultText(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportResultTextPatchCommand
    ) {
        val updated = tstReportInnerRepository.patchResultText(tstReqDt, tstReqNo, tstCd, command)
        if (updated == 0) throw UserDefinedException("NOT_FOUND", "TstReport not found: $tstReqDt/$tstReqNo/$tstCd")
    }

    override suspend fun deleteReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) {
        tstReportInnerRepository.deleteWithHistory(tstReqDt, tstReqNo, tstCd)
    }
}

private fun TstReportInfo.toResponse(subResults: List<TstSubRstInfo>) =
    TstReportResponse(
        tstReportId = tstReportId,
        tstReqDt = tstReqDt,
        tstReqNo = tstReqNo,
        tstCd = tstCd,
        transmissionId = transmissionId,
        memo = memo,
        limsRcvDtime = limsRcvDtime,
        rstShort = rstShort,
        rstTxt = rstTxt,
        atchGrupId = atchGrupId,
        rstUrl = rstUrl,
        deliveryYn = deliveryYn,
        deliveryCd = deliveryCd,
        deliveryDtime = deliveryDtime,
        deliverer = deliverer,
        creator = creator,
        createDtime = createDtime,
        updater = updater,
        updateDtime = updateDtime,
        subResults = subResults.map { TstSubRstItemResponse(tstSubCd = it.tstSubCd, tstRst = it.tstRst) }
            .takeIf { it.isNotEmpty() }
    )
