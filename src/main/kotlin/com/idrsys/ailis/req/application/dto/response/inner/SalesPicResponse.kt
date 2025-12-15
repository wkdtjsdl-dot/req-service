package com.idrsys.ailis.req.application.dto.response.inner

// 영업담당자 (내부 서비스용 )
data class SalesPicResponse(
    val empUserId: String,     // 고객코드
    val empUserNm: String,       // 고객명
    val salsTeamCd: String,     // 영업팀코드
)