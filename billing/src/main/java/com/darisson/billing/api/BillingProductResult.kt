package com.darisson.billing.api

sealed interface BillingProductResult {
    data class Success(val product: BillingProduct) : BillingProductResult
    data class Error(val message: String) : BillingProductResult
}