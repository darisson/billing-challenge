package com.darisson.billingchallenge.data.local

import com.darisson.billingchallenge.core.database.dao.PurchaseDao
import com.darisson.billingchallenge.data.mapper.toDomain
import com.darisson.billingchallenge.data.mapper.toEntity
import com.darisson.billingchallenge.domain.model.PurchaseRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PurchaseLocalDataSource(
    private val dao: PurchaseDao
) {
    fun observeHistory(): Flow<List<PurchaseRecord>> {
        return dao.observeHistory().map { list -> list.map { it.toDomain() } }
    }

    suspend fun insert(record: PurchaseRecord) {
        dao.insert(record.toEntity())
    }

    suspend fun deleteById(purchaseId: Long) {
        dao.deleteById(purchaseId)
    }
}