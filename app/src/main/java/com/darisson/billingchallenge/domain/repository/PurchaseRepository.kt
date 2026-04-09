package com.darisson.billingchallenge.domain.repository

import com.darisson.billingchallenge.domain.model.PurchaseRecord
import com.darisson.billingchallenge.domain.model.PurchaseStatus
import kotlinx.coroutines.flow.Flow

interface PurchaseRepository {
    fun observePurchaseStatus(): Flow<PurchaseStatus>
    fun observePurchaseHistory(): Flow<List<PurchaseRecord>>
    suspend fun savePurchase(record: PurchaseRecord)
    suspend fun cancelPurchase(purchaseId: Long)
}