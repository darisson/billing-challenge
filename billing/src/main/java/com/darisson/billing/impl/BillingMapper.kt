package com.darisson.billing.impl

import com.android.billingclient.api.ProductDetails
import com.darisson.billing.api.BillingProduct

internal fun ProductDetails.toBillingProduct(): BillingProduct {
    val offer = oneTimePurchaseOfferDetails
    return BillingProduct(
        productId = productId,
        title = name,
        description = description,
        formattedPrice = offer?.formattedPrice ?: "-"
    )
}