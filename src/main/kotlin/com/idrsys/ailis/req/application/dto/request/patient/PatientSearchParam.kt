package com.idrsys.ailis.req.application.dto.request.patient

data class PatientSearchParam(
    val startTstReqDt: String? = null,  // 의뢰일자 시작
    val endTstReqDt: String? = null,    // 의뢰일자 종료
    val startTstReqNo: Long? = null,     // 의뢰번호 시작
    val endTstReqNo: Long? = null,       // 의뢰번호 종료
    val deptCd: String? = null,         // 영업소 코드
    val custCdNm: String? = null,       // 고객코드/명 사용자 입력값 or 자동완성 선택시 고객코드명
    val custCd: String? = null,         // 자동완성 선택시 고객코드
    val custCds: List<String> = emptyList(), // 고객코드명 like 검색 join 용 in 절
    val patNm: String? = null           // 수진자명 like
)
