package com.darisson.billingchallenge.data.repository

import com.darisson.billing.api.BillingGateway
import com.darisson.billing.api.BillingPurchaseEvent
import com.darisson.billingchallenge.core.datastore.AppPreferences
import com.darisson.billingchallenge.data.local.PurchaseLocalDataSource
import com.darisson.billingchallenge.domain.model.PurchaseRecord
import com.darisson.billingchallenge.domain.model.PurchaseStatus
import com.darisson.billingchallenge.domain.repository.PurchaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PurchaseRepositoryImpl(
    private val billingGateway: BillingGateway,
    private val localDataSource: PurchaseLocalDataSource,
    private val appPreferences: AppPreferences
) : PurchaseRepository {

    override fun observePurchaseStatus(): Flow<PurchaseStatus> {
        return billingGateway.observePurchaseEvents().map { event ->
            when (event) {
                BillingPurchaseEvent.Idle -> PurchaseStatus.Idle
                BillingPurchaseEvent.Loading -> PurchaseStatus.Loading
                is BillingPurchaseEvent.Success -> PurchaseStatus.Success(
                    productId = event.productId,
                    orderId = event.orderId,
                    purchaseToken = event.purchaseToken
                )
                is BillingPurchaseEvent.Cancelled -> PurchaseStatus.Cancelled(event.message)
                is BillingPurchaseEvent.Error -> PurchaseStatus.Error(event.message)
            }
        }
    }

    override fun observePurchaseHistory(): Flow<List<PurchaseRecord>> {
        return localDataSource.observeHistory()
    }

    override suspend fun savePurchase(record: PurchaseRecord) {
        localDataSource.insert(record)
        appPreferences.setLastPurchaseToken(record.purchaseToken)
    }

    override suspend fun cancelPurchase(purchaseId: Long) {
        localDataSource.deleteById(purchaseId)
    }
}