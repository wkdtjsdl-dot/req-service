package com.idrsys.ailis.req.application.dto.request.linkInfo

data class ExternalRequestSearchParam(
    val startTstReqDt: String? = null,  // 전송일자 시작
    val endTstReqDt: String? = null,    // 전송일자 종료
    val custCdNm: String? = null,
    val custCd: String? = null,
    val isRegistered: Boolean? = null,
    val reqIfTypeCd: String? = null, // 연동분류 코드
)
