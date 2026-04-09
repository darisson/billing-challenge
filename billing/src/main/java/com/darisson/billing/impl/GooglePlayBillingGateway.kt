package com.darisson.billing.impl

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.darisson.billing.api.BillingGateway
import com.darisson.billing.api.BillingProductResult
import com.darisson.billing.api.BillingPurchaseEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resumeWithException

class GooglePlayBillingGateway(
    context: Context
) : BillingGateway, PurchasesUpdatedListener {

    private val purchaseEvents = MutableSharedFlow<BillingPurchaseEvent>(replay = 1)

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    private suspend fun connect() {
        if (billingClient.isReady) return

        suspendCancellableCoroutine { continuation ->
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (!continuation.isActive) return

                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        continuation.resumeWith(Result.success(Unit))
                    } else {
                        continuation.resumeWith(
                            Result.failure(
                                IllegalStateException(
                                    result.debugMessage.ifBlank {
                                        "Falha ao conectar com Google Play Billing"
                                    }
                                )
                            )
                        )
                    }
                }

                override fun onBillingServiceDisconnected() {
                    purchaseEvents.tryEmit(
                        BillingPurchaseEvent.Error("Billing service disconnected")
                    )
                }
            })
        }
    }

    private suspend fun queryProductDetails(productId: String): List<ProductDetails> {
        connect()

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()

        return suspendCancellableCoroutine { continuation ->
            billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
                if (!continuation.isActive) return@queryProductDetailsAsync

                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    continuation.resume(
                        queryProductDetailsResult.productDetailsList,
                        onCancellation = null
                    )
                } else {
                    continuation.resumeWithException(
                        IllegalStateException(
                            billingResult.debugMessage.ifBlank {
                                "Erro ao consultar produto"
                            }
                        )
                    )
                }
            }
        }
    }

    override fun observeProduct(productId: String): Flow<BillingProductResult> = flow {
        try {
            val products = queryProductDetails(productId)
            val product = products.firstOrNull()

            if (product != null) {
                emit(BillingProductResult.Success(product.toBillingProduct()))
            } else {
                emit(BillingProductResult.Error("Produto não encontrado na Play Console"))
            }
        } catch (e: Exception) {
            emit(BillingProductResult.Error(e.message ?: "Erro ao consultar produto"))
        }
    }

    override fun observePurchaseEvents(): Flow<BillingPurchaseEvent> = purchaseEvents.asSharedFlow()

    override fun launchPurchase(activity: Activity, productId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            purchaseEvents.emit(BillingPurchaseEvent.Loading)

            try {
                val productDetails = queryProductDetails(productId).firstOrNull()

                if (productDetails == null) {
                    purchaseEvents.emit(BillingPurchaseEvent.Error("Produto não encontrado"))
                    return@launch
                }

                val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    .build()

                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productParams))
                    .build()

                withContext(Dispatchers.Main) {
                    billingClient.launchBillingFlow(activity, billingFlowParams)
                }
            } catch (e: Exception) {
                purchaseEvents.emit(
                    BillingPurchaseEvent.Error(
                        e.message ?: "Erro ao iniciar fluxo de compra"
                    )
                )
            }
        }
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val purchase = purchases?.firstOrNull()
                if (purchase != null) {
                    handlePurchase(purchase)
                } else {
                    purchaseEvents.tryEmit(BillingPurchaseEvent.Error("Compra sem dados"))
                }
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                purchaseEvents.tryEmit(
                    BillingPurchaseEvent.Cancelled("Compra cancelada pelo usuário")
                )
            }

            else -> {
                purchaseEvents.tryEmit(
                    BillingPurchaseEvent.Error(
                        billingResult.debugMessage.ifBlank { "Erro desconhecido na compra" }
                    )
                )
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) {
            purchaseEvents.tryEmit(BillingPurchaseEvent.Error("Estado de compra inválido"))
            return
        }

        if (!purchase.isAcknowledged) {
            val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()

            billingClient.acknowledgePurchase(acknowledgeParams) { result ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    purchaseEvents.tryEmit(
                        BillingPurchaseEvent.Success(
                            productId = purchase.products.firstOrNull().orEmpty(),
                            purchaseToken = purchase.purchaseToken,
                            orderId = purchase.orderId
                        )
                    )
                } else {
                    purchaseEvents.tryEmit(
                        BillingPurchaseEvent.Error(
                            result.debugMessage.ifBlank { "Falha ao reconhecer compra" }
                        )
                    )
                }
            }
        } else {
            purchaseEvents.tryEmit(
                BillingPurchaseEvent.Success(
                    productId = purchase.products.firstOrNull().orEmpty(),
                    purchaseToken = purchase.purchaseToken,
                    orderId = purchase.orderId
                )
            )
        }
    }
}