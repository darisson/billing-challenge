package com.darisson.billingchallenge.app

import android.app.Application

class BillingChallengeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}