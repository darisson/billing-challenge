package com.darisson.billing.api

sealed interface BillingPurchaseEvent {
    data object Idle : BillingPurchaseEvent
    data object Loading : BillingPurchaseEvent
    data class Success(
        val productId: String,
        val purchaseToken: String,
        val orderId: String?
    ) : BillingPurchaseEvent
    data class Cancelled(val message: String) : BillingPurchaseEvent
    data class Error(val message: String) : BillingPurchaseEvent
}