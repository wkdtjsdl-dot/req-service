package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustCdNmAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustTstCdResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesDirectAcctAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesPicResponse
import com.idrsys.ailis.req.application.dto.response.inner.BaseUserAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.*
import com.idrsys.ailis.req.infrastructure.config.AppConfig
import com.idrsys.web.jwt.JwtProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.bodyToFlux
import java.time.LocalDate

@Component
class SalesServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) {
    private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "sales-service" }?.endPoint
            ?: throw IllegalStateException("sales-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    /**
     * 내 고객 목록 조회 (권한 기반 필터링)
     * @param accessToken JWT 토큰 (Cookie 헤더로 전달)
     */
    suspend fun getMyCustList(
        accessToken: String,
        custCdNm: String? = null,
        bzoffiCd: String? = null,
        custCds: List<String>? = null
    ): List<SalesCustBasicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs")
                    custCdNm?.let { builder.queryParam("custCdNm", it) }
                    bzoffiCd?.let { builder.queryParam("bzoffiCd", it) }
                    custCds?.takeIf { it.isNotEmpty() }?.forEach { custCd ->
                        builder.queryParam("custCds", custCd)
                    }
                    builder.build()
                }
                .header(HttpHeaders.COOKIE, "${JwtProvider.accessTokenKey}=$accessToken")
                .retrieve()
                .awaitBody<List<SalesCustBasicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * 내 고객코드/명 자동완성 조회 (권한 기반 필터링)
     * @param accessToken JWT 토큰 (Cookie 헤더로 전달)
     */
    fun getMyCustCdNmAutoCompleteList(
        accessToken: String,
        custCdNm: String? = null
    ): Flow<SalesCustCdNmAutoCompleteResponse> {
        return client.get()
            .uri { uriBuilder ->
                val builder = uriBuilder.path("/api/inner/custs/autoComplete/custCdNm")
                custCdNm?.let { builder.queryParam("custCdNm", it) }
                builder.build()
            }
            .header(HttpHeaders.COOKIE, "${JwtProvider.accessTokenKey}=$accessToken")
            .retrieve()
            .bodyToFlux<SalesCustCdNmAutoCompleteResponse>()
            .asFlow()
    }

    // ========== 기존 메서드 (JWT 없이 호출) ==========

    suspend fun getCustList(
        custCdNm: String? = null,
        bzoffiCd: String? = null,
        custCds: List<String>? = null
    ): List<SalesCustBasicResponse>? {
        if (custCdNm.isNullOrBlank() && bzoffiCd.isNullOrBlank() && custCds.isNullOrEmpty()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs")
                    custCdNm?.let { builder.queryParam("custCdNm", it) }
                    bzoffiCd?.let { builder.queryParam("bzoffiCd", it) }
                    custCds?.takeIf { it.isNotEmpty() }?.forEach { custCd ->
                        builder.queryParam("custCds", custCd)
                    }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesCustBasicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    suspend fun getSalsPicList(
        custCd: String? = null,
        empUserId: String? = null,
        empUserIds: List<String>? = null,
        custCds: List<String>? = null
    ): List<SalesPicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                        val builder = uriBuilder.path("/api/inner/custs/sals-pics")
                        empUserId?.let { builder.queryParam("empUserId", it) }
                        empUserIds?.takeIf { it.isNotEmpty() }?.forEach { empUserId ->
                            builder.queryParam("empUserIds", empUserId)
                        }
                        custCds?.takeIf { it.isNotEmpty() }?.forEach { custCd ->
                            builder.queryParam("custCds", custCd)
                        }
                        custCd?.let { builder.queryParam("custCd", it) }
                        builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesPicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    suspend fun getSalsPicAutoCompleteList(
        empUserIdNm: String? = null,
    ): List<SalesPicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                        val builder = uriBuilder.path("/api/inner/custs/sals-pics/auto-complete")
                        empUserIdNm?.let { builder.queryParam("empUserIdNm", it) }
                        builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesPicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    suspend fun getDirectAcctAutoCompleteList(
        directAcctCdNm: String? = null
    ): List<SalesDirectAcctAutoCompleteResponse>? {
        if (directAcctCdNm.isNullOrBlank()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/autoComplete/directAcctCdNm")
                    directAcctCdNm.let { builder.queryParam("directAcctCdNm", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesDirectAcctAutoCompleteResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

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
    ): SalesCustTstCdResponse? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/cust-tst-cds")
                        .queryParam("custCd", custCd)
                        .queryParam("custTstCd", custTstCd)
                        .build()
                }
                .retrieve()
                .awaitBody<SalesCustTstCdResponse>()
        } catch (ex: Exception) {
            null
        }
    }

    suspend fun getCustCharges(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<SalesCustChargeResponse>? {
        if (custCds.isEmpty() || tstCds.isEmpty()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/charges")
                    custCds.forEach { builder.queryParam("custCds", it) }
                    tstCds.forEach { builder.queryParam("tstCds", it) }
                    builder.queryParam("startDt", startDt)
                    builder.queryParam("endDt", endDt)
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesCustChargeResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    // ========== 엑셀 연동 설정 조회 ==========

    /**
     * 고객별 엑셀 연동 설정 조회 (정식)
     * headerInclYn: 헤더 포함 여부, skipRowCnt: 건너뛸 행 수
     *
     * @param custCd 고객코드
     * @return SalesExcelConfigResponse (non-null)
     */
    suspend fun getInterfaceConfig(
        custCd: String
    ): SalesExcelConfigResponse {
        return client.get()
            .uri("/api/inner/custs/by-cust-cd/{custCd}/interface-config", custCd)
            .retrieve()
            .awaitBody()
    }

    /**
     * 고객별 엑셀 필드 정보 조회 (정식)
     * colIdx, colType, targetPath, statDtlCd, ifFieldExps 포함
     *
     * @param custCd 고객코드
     * @return Flow<SalesIfFieldInfoResponse>
     */
    fun getExcelFields(
        custCd: String
    ): Flow<SalesIfFieldInfoResponse> {
        return client.get()
            .uri("/api/inner/custs/by-cust-cd/{custCd}/excel-fields", custCd)
            .retrieve()
            .bodyToFlux<SalesIfFieldInfoResponse>()
            .asFlow()
    }
}
