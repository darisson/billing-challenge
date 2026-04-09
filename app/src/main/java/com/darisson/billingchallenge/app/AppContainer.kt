package com.darisson.billingchallenge.app

import android.content.Context
import androidx.room.Room
import com.darisson.billing.fake.FakeBillingGateway
import com.darisson.billing.fake.FakeBillingScenario
import com.darisson.billingchallenge.core.database.AppDatabase
import com.darisson.billingchallenge.core.datastore.AppPreferences
import com.darisson.billingchallenge.data.local.PurchaseLocalDataSource
import com.darisson.billingchallenge.data.repository.ProductRepositoryImpl
import com.darisson.billingchallenge.data.repository.PurchaseRepositoryImpl
import com.darisson.billingchallenge.domain.usecase.CancelPurchaseUseCase
import com.darisson.billingchallenge.domain.usecase.ObserveProductUseCase
import com.darisson.billingchallenge.domain.usecase.ObservePurchaseHistoryUseCase
import com.darisson.billingchallenge.domain.usecase.ObservePurchaseStateUseCase
import com.darisson.billingchallenge.domain.usecase.SavePurchaseUseCase
import com.darisson.billingchallenge.domain.usecase.StartPurchaseUseCase

class AppContainer(context: Context) {

    private val billingGateway = FakeBillingGateway()

    private val database = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "billing_challenge.db"
    ).build()

    private val purchaseDao = database.purchaseDao()
    private val localDataSource = PurchaseLocalDataSource(purchaseDao)
    val appPreferences = AppPreferences(context)

    private val productRepository = ProductRepositoryImpl(billingGateway)
    private val purchaseRepository = PurchaseRepositoryImpl(
        billingGateway = billingGateway,
        localDataSource = localDataSource,
        appPreferences = appPreferences
    )

    val observeProductUseCase = ObserveProductUseCase(productRepository)
    val startPurchaseUseCase = StartPurchaseUseCase(productRepository)
    val observePurchaseHistoryUseCase = ObservePurchaseHistoryUseCase(purchaseRepository)
    val observePurchaseStateUseCase = ObservePurchaseStateUseCase(purchaseRepository)
    val savePurchaseUseCase = SavePurchaseUseCase(purchaseRepository)
    val cancelPurchaseUseCase = CancelPurchaseUseCase(purchaseRepository)
}