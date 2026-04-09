package com.darisson.billingchallenge.domain.usecase

import com.darisson.billingchallenge.domain.repository.PurchaseRepository

class ObservePurchaseHistoryUseCase(
    private val repository: PurchaseRepository
) {
    operator fun invoke() = repository.observePurchaseHistory()
}