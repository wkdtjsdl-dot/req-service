package com.idrsys.ailis.req.application.dto.response.inner

// 영업담당자 (내부 서비스용 )
data class SalesPicResponse(
    val empUserId: String,     // 영업담당자ID
    val empUserNm: String,       // 영업담당자명
    val salsTeamCd: String,     // 영업팀코드
    val custCd: String?         // 고객코드
)