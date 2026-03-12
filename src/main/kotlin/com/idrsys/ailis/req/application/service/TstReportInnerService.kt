package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportAttachmentPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportReplaceCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportResultTextPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstReportResponse
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportInnerRepository
import com.idrsys.ailis.req.application.usecase.TstReportInnerUseCase
import com.idrsys.web.exception.UserDefinedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = false)
class TstReportInnerService(
    private val tstReportInnerRepository: TstReportInnerRepository
) : TstReportInnerUseCase {

    @Transactional(readOnly = true)
    override suspend fun getReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstReportResponse? {
        val info = tstReportInnerRepository.findByKey(tstReqDt, tstReqNo, tstCd) ?: return null
        return info.toResponse()
    }

    override suspend fun upsertReport(command: TstReportUpsertCommand): TstReportResponse {
        return tstReportInnerRepository.upsert(command).toResponse()
    }

    override suspend fun replaceReport(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportReplaceCommand
    ): TstReportResponse {
        return tstReportInnerRepository.replace(tstReqDt, tstReqNo, tstCd, command).toResponse()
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

private fun TstReportInfo.toResponse() =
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
        updateDtime = updateDtime
    )
