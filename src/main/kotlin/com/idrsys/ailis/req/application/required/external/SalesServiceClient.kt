package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.req.application.dto.response.external.SalesIfFieldInfoResponse
import kotlinx.coroutines.flow.Flow

interface SalesServiceClient {
    suspend fun getInterfaceConfig(custCd: String): SalesExcelConfigResponse
    fun getExcelFields(custCd: String): Flow<SalesIfFieldInfoResponse>
}
