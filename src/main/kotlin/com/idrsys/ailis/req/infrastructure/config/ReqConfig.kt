package com.idrsys.ailis.req.infrastructure.config

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import io.r2dbc.postgresql.codec.Json
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.ReadingConverter
import org.springframework.data.convert.WritingConverter

@Configuration
class ReqConfig {

    /**
     * PostgreSQL JSONB → Map<String, Any> 변환
     * (ExcelReqInfo.payload 조회 시 사용)
     */
    @Bean
    fun pgJsonToMapConverter(om: ObjectMapper): Converter<Json, Map<String, Any>> =
        PgJsonToMapConverter(om)

    /**
     * Map<String, Any> → PostgreSQL JSONB 변환
     * (ExcelReqInfo.payload 저장 시 사용)
     */
    @Bean
    fun mapToPgJsonConverter(om: ObjectMapper): Converter<Map<String, Any>, Json> =
        MapToPgJsonConverter(om)

    /**
     * String → PostgreSQL JSONB 변환
     * (프론트엔드에서 JSON string으로 전송 시 사용)
     */
    @Bean
    fun stringToPgJsonConverter(): Converter<String, Json> =
        StringToPgJsonConverter()

    @ReadingConverter
    class PgJsonToMapConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<Json, Map<String, Any>> {
        override fun convert(source: Json): Map<String, Any> {
            val raw = source.asString()
            if (raw.isNullOrBlank()) return emptyMap()

            return objectMapper.readValue(
                raw,
                object : TypeReference<Map<String, Any>>() {}
            )
        }
    }

    @WritingConverter
    class MapToPgJsonConverter(
        private val objectMapper: ObjectMapper
    ) : Converter<Map<String, Any>, Json> {
        override fun convert(source: Map<String, Any>): Json {
            return Json.of(objectMapper.writeValueAsString(source))
        }
    }

    @WritingConverter
    class StringToPgJsonConverter : Converter<String, Json> {
        override fun convert(source: String): Json {
            return Json.of(if (source.isBlank()) "{}" else source)
        }
    }
}
