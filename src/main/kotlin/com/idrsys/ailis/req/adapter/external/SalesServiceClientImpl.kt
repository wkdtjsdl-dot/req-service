package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.req.application.required.external.SalesServiceClient
import com.idrsys.ailis.req.infrastructure.config.AppConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
class SalesServiceClientImpl(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : SalesServiceClient {

    private val webClient: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "sales-service" }?.endPoint
            ?: throw IllegalStateException("sales-service endpoint not found in configuration")
        webClient = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    override suspend fun getInterfaceConfig(custCd: String): SalesExcelConfigResponse {
        return webClient.get()
            .uri("/api/inner/custs/{custCd}/interface-config", custCd)
            .retrieve()
            .bodyToMono(SalesExcelConfigResponse::class.java)
            .awaitSingle()
    }

    override fun getExcelFields(custCd: String): Flow<SalesIfFieldInfoResponse> {
        return webClient.get()
            .uri("/api/inner/custs/{custCd}/excel-fields", custCd)
            .retrieve()
            .bodyToFlux(SalesIfFieldInfoResponse::class.java)
            .asFlow()
    }
}
