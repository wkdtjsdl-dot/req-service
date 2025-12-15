package com.idrsys.ailis.req.application.dto.response.inner

// 고객 기본정보 (내부 서비스용 - 최소한의 데이터만)
data class SalesCustBasicResponse(
    val custCd: String,     // 고객코드
    val custNm: String,     // 고객명
    val telNo: String?,      // 전화번호
    val branchCd: String?,   // 지점코드
    val bzoffiCd: String?   // 영업소코드

)