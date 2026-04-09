package com.darisson.billingchallenge.domain.usecase

import com.darisson.billingchallenge.domain.model.PurchaseRecord
import com.darisson.billingchallenge.domain.repository.PurchaseRepository

class SavePurchaseUseCase(
    private val repository: PurchaseRepository
) {
    suspend operator fun invoke(record: PurchaseRecord) {
        repository.savePurchase(record)
    }
}