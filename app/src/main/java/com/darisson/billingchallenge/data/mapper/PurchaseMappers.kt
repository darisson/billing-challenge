package com.darisson.billingchallenge.data.mapper

import com.darisson.billingchallenge.core.database.entity.PurchaseEntity
import com.darisson.billingchallenge.domain.model.PurchaseRecord

fun PurchaseEntity.toDomain() = PurchaseRecord(
    id = id,
    productId = productId,
    productName = productName,
    orderId = orderId,
    purchaseToken = purchaseToken,
    purchasedAt = purchasedAt
)

fun PurchaseRecord.toEntity() = PurchaseEntity(
    id = id,
    productId = productId,
    productName = productName,
    orderId = orderId,
    purchaseToken = purchaseToken,
    purchasedAt = purchasedAt
)