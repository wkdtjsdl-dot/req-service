package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.response.inner.TestItemSpecimensResponse
import com.idrsys.ailis.req.application.required.external.TstServicePort
import com.idrsys.ailis.req.infrastructure.config.AppConfig
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

@Component
class TstServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
): TstServicePort {
    private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "tst-service" }?.endPoint
            ?: throw IllegalStateException("tst-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    override suspend fun getSpecimensByTstCds(
        tstCds: List<String>?
    ): List<TestItemSpecimensResponse>? {
        if (tstCds.isNullOrEmpty()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/bts/item/specimens")
                    builder.queryParam("cds", tstCds.joinToString(","))
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<TestItemSpecimensResponse>>()
        } catch (ex: Exception) {
            null
        }
    }
}
