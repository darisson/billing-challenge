package com.darisson.billing.api

import android.app.Activity
import kotlinx.coroutines.flow.Flow

interface BillingGateway {
    fun observeProduct(productId: String): Flow<BillingProductResult>
    fun observePurchaseEvents(): Flow<BillingPurchaseEvent>
    fun launchPurchase(activity: Activity, productId: String)
}