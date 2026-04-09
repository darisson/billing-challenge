package com.darisson.billingchallenge.domain.repository

import android.app.Activity
import com.darisson.billingchallenge.domain.model.ProductResult
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeProduct(productId: String): Flow<ProductResult>
    fun startPurchase(activity: Activity, productId: String)
}