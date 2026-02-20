package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.response.inner.TestItemSpecimensResponse

/**
 * test-service 검사 관련 Client (Port)
 */
interface TstServicePort {
    suspend fun getSpecimensByTstCds(tstCds: List<String>? = null): List<TestItemSpecimensResponse>?
}

