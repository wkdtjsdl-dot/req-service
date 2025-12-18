package com.idrsys.ailis.req.adapter.repository.refItem

import com.idrsys.ailis.req.application.required.repository.refItem.RefItemRepository
import com.idrsys.ailis.req.domain.model.RefItem
import kotlinx.coroutines.flow.toList
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface RefItemDataRepository : CoroutineCrudRepository<RefItem, String>

@Repository
class RefItemRepositoryImpl(
    private val refItemDataRepository: RefItemDataRepository
) : RefItemRepository {
    override suspend fun save(refItem: RefItem): RefItem {
        return refItemDataRepository.save(refItem)
    }

    override suspend fun saveAll(refItems: List<RefItem>): List<RefItem> {
        return refItemDataRepository.saveAll(refItems).toList()
    }
}
