package com.darisson.billingchallenge.presentation.product

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.darisson.billingchallenge.domain.model.ProductResult
import com.darisson.billingchallenge.domain.model.PurchaseRecord
import com.darisson.billingchallenge.domain.model.PurchaseStatus
import com.darisson.billingchallenge.domain.usecase.CancelPurchaseUseCase
import com.darisson.billingchallenge.domain.usecase.ObserveProductUseCase
import com.darisson.billingchallenge.domain.usecase.ObservePurchaseHistoryUseCase
import com.darisson.billingchallenge.domain.usecase.ObservePurchaseStateUseCase
import com.darisson.billingchallenge.domain.usecase.SavePurchaseUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel(
    private val observeProductUseCase: ObserveProductUseCase,
    private val observePurchaseHistoryUseCase: ObservePurchaseHistoryUseCase,
    private val observePurchaseStateUseCase: ObservePurchaseStateUseCase,
    private val savePurchaseUseCase: SavePurchaseUseCase,
    private val cancelPurchaseUseCase: CancelPurchaseUseCase,
    private val startPurchase: (Activity, String) -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductUiState(isLoading = true))
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    private val productId = "premium_coffee"

    init {
        observeProduct()
        observePurchaseHistory()
        observePurchaseStatus()
    }

    private fun observeProduct() {
        viewModelScope.launch {
            observeProductUseCase(productId).collect { result ->
                when (result) {
                    is ProductResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            product = result.product,
                            errorMessage = null
                        )
                    }
                    is ProductResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    private fun observePurchaseHistory() {
        viewModelScope.launch {
            observePurchaseHistoryUseCase().collect { history ->
                _uiState.value = _uiState.value.copy(history = history)
            }
        }
    }

    private fun observePurchaseStatus() {
        viewModelScope.launch {
            observePurchaseStateUseCase().collect { status ->
                _uiState.value = _uiState.value.copy(purchaseStatus = status)

                if (status is PurchaseStatus.Success) {
                    val product = _uiState.value.product
                    if (product != null) {
                        savePurchaseUseCase(
                            PurchaseRecord(
                                productId = product.id,
                                productName = product.name,
                                orderId = status.orderId,
                                purchaseToken = status.purchaseToken,
                                purchasedAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
        }
    }

    fun onBuyClicked(activity: Activity) {
        val product = _uiState.value.product ?: return
        startPurchase(activity, product.id)
    }

    fun onCancelPurchaseClicked(purchaseId: Long) {
        viewModelScope.launch {
            cancelPurchaseUseCase(purchaseId)
            _uiState.value = _uiState.value.copy(
                purchaseStatus = PurchaseStatus.Cancelled("Compra cancelada")
            )
        }
    }

    fun clearPurchaseStatusMessage() {
        _uiState.value = _uiState.value.copy(
            purchaseStatus = PurchaseStatus.Idle
        )
    }

    class Factory(
        private val observeProductUseCase: ObserveProductUseCase,
        private val observePurchaseHistoryUseCase: ObservePurchaseHistoryUseCase,
        private val observePurchaseStateUseCase: ObservePurchaseStateUseCase,
        private val savePurchaseUseCase: SavePurchaseUseCase,
        private val cancelPurchaseUseCase: CancelPurchaseUseCase,
        private val startPurchase: (Activity, String) -> Unit
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductViewModel(
                observeProductUseCase,
                observePurchaseHistoryUseCase,
                observePurchaseStateUseCase,
                savePurchaseUseCase,
                cancelPurchaseUseCase,
                startPurchase
            ) as T
        }
    }
}