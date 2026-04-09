package com.darisson.billingchallenge.domain.usecase

import com.darisson.billingchallenge.domain.repository.PurchaseRepository

class CancelPurchaseUseCase(
    private val repository: PurchaseRepository
) {
    suspend operator fun invoke(purchaseId: Long) {
        repository.cancelPurchase(purchaseId)
    }
}