package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesPicsResponse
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
        custCd: String? = null
    ): List<SalesPicsResponse>? {
        if (custCd.isNullOrBlank()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/custs/sals-pics")
                        .queryParam("custCd", custCd)
                        .build()
                }
                .retrieve()
                .awaitBody<List<SalesPicsResponse>>()
        } catch (ex: Exception) {
            null
        }
    }
}