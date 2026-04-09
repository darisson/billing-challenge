package com.darisson.billingchallenge.domain.usecase

import com.darisson.billingchallenge.domain.repository.ProductRepository

class ObserveProductUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(productId: String) = repository.observeProduct(productId)
}