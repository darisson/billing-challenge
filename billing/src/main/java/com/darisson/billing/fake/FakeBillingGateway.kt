package com.darisson.billing.fake

import android.app.Activity
import com.darisson.billing.api.BillingGateway
import com.darisson.billing.api.BillingProduct
import com.darisson.billing.api.BillingProductResult
import com.darisson.billing.api.BillingPurchaseEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

class FakeBillingGateway(
    private val scenario: FakeBillingScenario = FakeBillingScenario.SUCCESS
) : BillingGateway {

    private val purchaseEvents = MutableSharedFlow<BillingPurchaseEvent>(replay = 1)

    override fun observeProduct(productId: String): Flow<BillingProductResult> = flow {
        emit(
            BillingProductResult.Success(
                BillingProduct(
                    productId = productId,
                    title = "Premium Coffee",
                    description = "Produto mockado para demonstração do fluxo de compra.",
                    formattedPrice = "R$ 9,90"
                )
            )
        )
    }

    override fun observePurchaseEvents(): Flow<BillingPurchaseEvent> {
        return purchaseEvents.asSharedFlow()
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        CoroutineScope(Dispatchers.Main).launch {
            purchaseEvents.emit(BillingPurchaseEvent.Loading)
            delay(1200)

            when (scenario) {
                FakeBillingScenario.SUCCESS -> {
                    purchaseEvents.emit(
                        BillingPurchaseEvent.Success(
                            productId = productId,
                            purchaseToken = "fake_purchase_token_123",
                            orderId = "FAKE-ORDER-001"
                        )
                    )
                }

                FakeBillingScenario.ERROR -> {
                    purchaseEvents.emit(
                        BillingPurchaseEvent.Error("Falha simulada na compra")
                    )
                }

                FakeBillingScenario.CANCELLED -> {
                    purchaseEvents.emit(
                        BillingPurchaseEvent.Cancelled("Compra cancelada pelo usuário")
                    )
                }
            }
        }
    }
}