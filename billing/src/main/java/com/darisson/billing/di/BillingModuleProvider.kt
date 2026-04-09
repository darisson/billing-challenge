package com.darisson.billing.di

import android.content.Context
import com.darisson.billing.api.BillingGateway
import com.darisson.billing.impl.GooglePlayBillingGateway

object BillingModuleProvider {
    fun provideBillingGateway(context: Context): BillingGateway {
        return GooglePlayBillingGateway(context.applicationContext)
    }
}