package com.darisson.billingchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.darisson.billingchallenge.app.BillingChallengeApp
import com.darisson.billingchallenge.presentation.navigation.AppNavGraph
import com.darisson.billingchallenge.presentation.product.ProductViewModel
import com.darisson.billingchallenge.ui.theme.BillingChallengeTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = (application as BillingChallengeApp).container

        setContent {
            BillingChallengeTheme {
                val productViewModel: ProductViewModel = viewModel(
                    factory = ProductViewModel.Factory(
                        observeProductUseCase = container.observeProductUseCase,
                        observePurchaseHistoryUseCase = container.observePurchaseHistoryUseCase,
                        observePurchaseStateUseCase = container.observePurchaseStateUseCase,
                        savePurchaseUseCase = container.savePurchaseUseCase,
                        cancelPurchaseUseCase = container.cancelPurchaseUseCase,
                        startPurchase = { activity, productId ->
                            container.startPurchaseUseCase(activity, productId)
                        }
                    )
                )

                AppNavGraph(viewModel = productViewModel)
            }
        }
    }
}