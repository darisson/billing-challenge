package com.darisson.billingchallenge.domain.usecase

import android.app.Activity
import com.darisson.billingchallenge.domain.repository.ProductRepository

class StartPurchaseUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(activity: Activity, productId: String) {
        repository.startPurchase(activity, productId)
    }
}