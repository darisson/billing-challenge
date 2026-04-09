package com.darisson.billingchallenge.domain.model

sealed interface PurchaseStatus {
    data object Idle : PurchaseStatus
    data object Loading : PurchaseStatus
    data class Success(
        val productId: String,
        val orderId: String?,
        val purchaseToken: String
    ) : PurchaseStatus
    data class Cancelled(val message: String) : PurchaseStatus
    data class Error(val message: String) : PurchaseStatus
}