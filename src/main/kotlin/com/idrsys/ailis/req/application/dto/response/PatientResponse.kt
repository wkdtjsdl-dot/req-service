package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate

data class PatientListResponse(
    val patientId: String,       // UUID
    val tstReqDt: LocalDate,     // 접수일자
    val tstReqNo: Long,          // 접수번호
    val patBday: LocalDate?,     // 생년월일
    val patNm: String?,          // 수진자명
    val hospChartNo: String?,    // 차트번호
    val tstReqStatCd: String?,   // 의뢰상태(RQST)
    val custCd: String?,         // 고객코드   rbs_patient.direct_acct_cd
    val custNm: String?          // 고객명    rbs_patient.direct_acct_cd -> scs_cust_mst.cust_nm 으로 치환
)
