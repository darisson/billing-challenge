package com.darisson.billingchallenge.domain.model

data class PurchaseRecord(
    val id: Long = 0,
    val productId: String,
    val productName: String,
    val orderId: String?,
    val purchaseToken: String,
    val purchasedAt: Long
)