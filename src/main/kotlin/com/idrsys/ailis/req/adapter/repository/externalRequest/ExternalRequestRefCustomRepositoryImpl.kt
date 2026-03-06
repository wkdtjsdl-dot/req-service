package com.idrsys.ailis.req.adapter.repository.externalRequest

import com.idrsys.ailis.req.application.dto.payload.Extensions
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRefCustomRepository
import com.idrsys.ailis.req.domain.model.ExternalReferenceInfo
import kotlinx.coroutines.flow.toList
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ExternalReferenceRepository : CoroutineCrudRepository<ExternalReferenceInfo, String> {
    fun findAllByCustCdAndCustTstReqNo(custCd: String, custTstReqNo: String): kotlinx.coroutines.flow.Flow<ExternalReferenceInfo>
}

@Repository
class ExternalRequestRefCustomRepositoryImpl(
    private val externalReferenceRepository: ExternalReferenceRepository
) : ExternalRequestRefCustomRepository {
    override suspend fun saveExtensions(
        custCd: String,
        custTstReqNo: String,
        extensions: List<Extensions>
    ): List<ExternalReferenceInfo> {
        val entities = extensions.map {
            ExternalReferenceInfo.create(
                custCd = custCd,
                custTstReqNo = custTstReqNo,
                refCd = it.refCd,
                refCont = it.refCont
            )
        }
        return externalReferenceRepository.saveAll(entities).toList()
    }

    override suspend fun findExtensions(custCd: String, custTstReqNo: String): List<ExternalReferenceInfo> {
        return externalReferenceRepository.findAllByCustCdAndCustTstReqNo(custCd, custTstReqNo).toList()
    }
}
