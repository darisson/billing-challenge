package com.darisson.billingchallenge.data.repository

import android.app.Activity
import com.darisson.billing.api.BillingGateway
import com.darisson.billing.api.BillingProductResult
import com.darisson.billingchallenge.domain.model.Product
import com.darisson.billingchallenge.domain.model.ProductResult
import com.darisson.billingchallenge.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepositoryImpl(
    private val billingGateway: BillingGateway
) : ProductRepository {

    override fun observeProduct(productId: String): Flow<ProductResult> {
        return billingGateway.observeProduct(productId).map { result ->
            when (result) {
                is BillingProductResult.Success -> ProductResult.Success(
                    Product(
                        id = result.product.productId,
                        name = result.product.title,
                        description = result.product.description,
                        price = result.product.formattedPrice
                    )
                )
                is BillingProductResult.Error -> ProductResult.Error(result.message)
            }
        }
    }

    override fun startPurchase(activity: Activity, productId: String) {
        billingGateway.launchPurchase(activity, productId)
    }
}