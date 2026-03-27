package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

// 수진자 목록
data class PatientListResponse(
    val patientId: String,       // UUID
    val tstReqDt: LocalDate,     // 접수일자
    val tstReqNo: Long,          // 접수번호
    val patBday: LocalDate?,     // 생년월일
    val patNm: String?,          // 수진자명
    val hospChartNo: String?,    // 차트번호
    val tstReqStatCd: String?,   // 의뢰상태(RQST)
    val tstReqStatNm: String?,   // 의뢰상태명
    val directAcctCd: String,    // 직접거래처코드
    val directAcctNm: String?,   // 직접거래처명   cust_mst name 치환
    val custCd: String,          // 고객코드
    val custNm: String?,         // 고객명        cust_mst name 치환
    val patAge: Int?,            // 나이
    val patGenderCd: String?,    // 성별 코드
    val memo: String?,           // 메모
    val mediSbjtNm: String?,     // 산과
    val drNm: String?,           // 의사
    val sikRoom: String?,        // 병동
    val creator: String,         // 생성자
    val createDtime: LocalDateTime, // 생성일시
    // (inner 조건: req_scm.rbs_patient.cust_cd = sales_scm.scs_cust_mst.cust_cd
    // and sales_scm.scs_cust_mst.bzoffi_cd = base_scm.cco_dept.dept_nm)
    val bzoffiCd: String?,       // 영업소 코드
    val bzoffiNm: String?        // 영업소명
)

// 수진자 상세
data class PatientDetailResponse(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val patNm: String?,
    val patRrn1: String?,
    val patRrn2: String?,
    val patGenderCd: String?,
    val patBday: LocalDate?,
    val patAge: Int?,
    val patEmail: String?,
    val directAcctCd: String,
    val directAcctBar: String?,
    val custCd: String,
    val hospChartNo: String?,
    val memo: String?,
    val reportLanCd: String,
    val remark: String?,
    val reqRegYn: Boolean,
    val agmtRegYn: Boolean,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val spcmTakeDt: LocalDate?,
    val spcmCnt: Int?,
    val atchFileGrupId: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

// 수진자 파일그룹 업데이트 응답
data class PatientFileGroupUpdateResponse(
    val patientId: String
)

// 수진자 목록
data class PatientHstListResponse(
    val patientHstId: String,       // UUID
    val tstReqDivCd: String?,    // 의뢰구분(RQDV)
    val tstReqStatCd: String?,   // 의뢰상태(RQST)
    val tstReqDt: LocalDate,     // 접수일자
    val tstReqNo: Long,          // 접수번호
    val directAcctCd: String,    // 직접거래처코드
    val directAcctNm: String?,   // 직접거래처명   cust_mst name 치환
    val custCd: String,          // 고객코드
    val custNm: String?,         // 고객명        cust_mst name 치환
    val patNm: String?,          // 수진자명
    val hstMemo: String?,       // 이력메모
    val workDtime: LocalDateTime // 생성일시
)

data class PatientDocumentStatusResponse(
    val tstReqDivCd: String?,           // 의뢰 구분 코드 (RQDV)
    val tstReqStatCd: String?,          // 의뢰 상태 코드 (RQST_S)
    val tstReqDt: String?,              // 의뢰일자
    val tstReqNo: String?,              // 의뢰번호
    val patientId: String,              // 수진자 고유 id
    val patNm: String?,                 // 수진자명
    val custCd: String?,                // 고객코드
    val custNm: String?,                // 고객명
    val directAcctCd: String?,          // 직접거래처 코드
    val directAcctNm: String?,          // 직접거래처 명
    val bzoffiCd: String?,              // 영업소 코드
    val bzoffiNm: String?,              // 영업소명
    val atchFileGrupId: String?,       // 첨부파일그룹아이디
    val reqRegYn: Boolean?,          // 의뢰서 유무
    val agmtRegYn: Boolean?,         // 동의서 유무
    val files: List<PatientDocumentFileDto> = emptyList()
)

data class PatientDocumentFileDto(
    val atchFileId: String,            // 첨부파일아이디
    val addInfoCd: String             // 파일유형코드 (동의서, 의뢰서)
)

data class PatientBatchLookupResult(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patientId: String,
    val atchFileGrupId: String?
)

