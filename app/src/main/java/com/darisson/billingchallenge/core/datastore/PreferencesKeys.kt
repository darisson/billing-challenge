package com.darisson.billingchallenge.core.datastore

import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey

object PreferencesKeys {
    val HAS_OPENED_APP = booleanPreferencesKey("has_opened_app")
    val LAST_PURCHASE_TOKEN = stringPreferencesKey("last_purchase_token")
}