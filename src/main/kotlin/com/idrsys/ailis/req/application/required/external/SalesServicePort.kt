package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.request.inner.SalesApprInfoCreateRequest
import com.idrsys.ailis.req.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustCdNmAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustChargeResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustTstCdResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesDirectAcctAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesPicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesValidateTstMappingResponse
import com.idrsys.web.jwt.JwtProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.http.HttpHeaders
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.bodyToFlux
import java.time.LocalDate

interface SalesServicePort {
    suspend fun getMyCustList(
        accessToken: String,
        custCdNm: String? = null,
        bzoffiCd: String? = null,
        custCds: List<String>? = null
    ): List<SalesCustBasicResponse>?

    /**
     * 내 고객코드/명 자동완성 조회 (권한 기반 필터링)
     * @param accessToken JWT 토큰 (Cookie 헤더로 전달)
     */
    fun getMyCustCdNmAutoCompleteList(
        accessToken: String,
        custCdNm: String? = null
    ): Flow<SalesCustCdNmAutoCompleteResponse>

    // ========== 기존 메서드 (JWT 없이 호출) ==========

    suspend fun getCustList(
        custCdNm: String? = null,
        bzoffiCd: String? = null,
        custCds: List<String>? = null
    ): List<SalesCustBasicResponse>?

    suspend fun getSalsPicList(
        custCd: String? = null,
        empUserId: String? = null,
        empUserIds: List<String>? = null,
        custCds: List<String>? = null
    ): List<SalesPicResponse>?

    suspend fun getSalsPicAutoCompleteList(
        empUserIdNm: String? = null,
    ): List<SalesPicResponse>?

    suspend fun getDirectAcctAutoCompleteList(
        directAcctCdNm: String? = null
    ): List<SalesDirectAcctAutoCompleteResponse>?

    /**
     * 고객코드 + 고객검사코드로 내부 검사코드 조회
     * 엑셀 업로드 시 고객검사코드 → 내부검사코드 변환에 사용
     *
     * @param custCd 고객코드
     * @param custTstCd 고객검사코드
     * @return SalesCustTstCdResponse (tstCd는 nullable)
     */
    suspend fun getTstCdByCustTstCd(
        custCd: String,
        custTstCd: String
    ): SalesCustTstCdResponse?

    suspend fun getCustCharges(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<SalesCustChargeResponse>?

    suspend fun getInterfaceConfig(custCd: String): SalesExcelConfigResponse
    fun getExcelFields(custCd: String): Flow<SalesIfFieldInfoResponse>

    /**
     * 고객검사코드 매핑 일괄 유효성 검사
     * 엑셀 업로드 시 고객검사코드 목록의 유효성을 일괄 검증
     *
     * @param custCd 고객코드
     * @param tstCds 검증할 검사코드 목록
     * @return SalesValidateTstMappingResponse (invalidCodes: 유효하지 않은 코드 목록)
     */
    suspend fun validateCustTstMappings(
        custCd: String,
        tstCds: List<String>
    ): SalesValidateTstMappingResponse?

    // ========== 결재정보 API ==========

    /**
     * 결재정보번호 시퀀스 발급
     */
    suspend fun getNextApprInfoNo(): Long

    /**
     * 결재라인 일괄 저장
     */
    suspend fun saveApprInfos(apprInfos: List<SalesApprInfoCreateRequest>)

    /**
     * 결재라인 삭제 (apprInfoNo로 전체 삭제)
     */
    suspend fun deleteApprInfoByNo(apprInfoNo: Long)
}
