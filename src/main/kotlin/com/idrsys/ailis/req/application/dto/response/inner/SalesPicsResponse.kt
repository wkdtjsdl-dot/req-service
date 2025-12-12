package com.idrsys.ailis.req.application.dto.response.inner

// 영업담당자 (내부 서비스용 )
data class SalesPicsResponse(
    val empUserId: String,     // 고객코드
    val salsTeamCd: String,     // 고객명
    val empUserNm: String?   // 영업소코드
)