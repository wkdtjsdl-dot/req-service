package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesDirectAcctAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesPicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesUserAutoCompleteResponse
import com.idrsys.ailis.req.infrastructure.config.AppConfig
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

@Component
class SalesServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) {
    final private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "sales-service" }?.endPoint
            ?: throw IllegalStateException("sales-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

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
        empUserIds: List<String>? = null
    ): List<SalesPicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                        val builder = uriBuilder.path("/api/inner/custs/sals-pics")
                        empUserId?.let { builder.queryParam("empUserId", it) }
                        empUserIds?.takeIf { it.isNotEmpty() }?.forEach { empUserId ->
                            builder.queryParam("empUserIds", empUserId)
                        }
                        builder.queryParam("custCd", custCd)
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
                    directAcctCdNm?.let { builder.queryParam("directAcctCdNm", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesDirectAcctAutoCompleteResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    suspend fun getUserAutoCompleteList(
        creatorNm: String? = null
    ): List<SalesUserAutoCompleteResponse>? {
        if (creatorNm.isNullOrBlank()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/users/autoComplete")
                    creatorNm?.let { builder.queryParam("userNm", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesUserAutoCompleteResponse>>()
        } catch (ex: Exception) {
            null
        }
    }
}