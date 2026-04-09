package com.darisson.billing.api

data class BillingProduct(
    val productId: String,
    val title: String,
    val description: String,
    val formattedPrice: String
)