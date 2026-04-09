package com.darisson.billingchallenge.domain.usecase

import com.darisson.billingchallenge.domain.repository.PurchaseRepository

class ObservePurchaseStateUseCase(
    private val repository: PurchaseRepository
) {
    operator fun invoke() = repository.observePurchaseStatus()
}