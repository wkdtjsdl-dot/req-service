package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate

// 수진자 목록
data class PatientListResponse(
    val patientId: String,       // UUID
    val tstReqDt: LocalDate,     // 접수일자
    val tstReqNo: Long,          // 접수번호
    val patBday: LocalDate?,     // 생년월일
    val patNm: String?,          // 수진자명
    val hospChartNo: String?,    // 차트번호
    val tstReqStatCd: String?,   // 의뢰상태(RQST)
    val directAcctCd: String,    // 직접거래처코드
    val directAcctNm: String?,   // 직접거래처명   cust_mst name 치환
    val custCd: String,          // 고객코드
    val custNm: String?,         // 고객명        cust_mst name 치환
    val patAge: Int?,            // 나이
    val patGenderCd: String?,    // 성별 코드
    // (inner 조건: req_scm.rbs_patient.cust_cd = sales_scm.scs_cust_mst.cust_cd
    // and sales_scm.scs_cust_mst.bzoffi_cd = base_scm.cco_dept.dept_nm)
    val bzoffiCd: String?,       // 영업소 코드
    val bzoffiNm: String?        // 영업소명
)

