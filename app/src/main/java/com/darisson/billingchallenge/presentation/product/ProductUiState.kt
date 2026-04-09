package com.darisson.billingchallenge.presentation.product

import com.darisson.billingchallenge.domain.model.Product
import com.darisson.billingchallenge.domain.model.PurchaseRecord
import com.darisson.billingchallenge.domain.model.PurchaseStatus

data class ProductUiState(
    val isLoading: Boolean = false,
    val product: Product? = null,
    val purchaseStatus: PurchaseStatus = PurchaseStatus.Idle,
    val history: List<PurchaseRecord> = emptyList(),
    val errorMessage: String? = null
)