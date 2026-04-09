package com.darisson.billingchallenge.domain.model

sealed interface ProductResult {
    data class Success(val product: Product) : ProductResult
    data class Error(val message: String) : ProductResult
}