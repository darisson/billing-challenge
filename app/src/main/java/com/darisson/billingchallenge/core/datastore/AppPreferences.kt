package com.darisson.billingchallenge.core.datastore

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "app_preferences")

class AppPreferences(
    private val context: Context
) {
    val hasOpenedAppFlow = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.HAS_OPENED_APP] ?: false
    }

    suspend fun setHasOpenedApp(value: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.HAS_OPENED_APP] = value
        }
    }

    suspend fun setLastPurchaseToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.LAST_PURCHASE_TOKEN] = token
        }
    }

    val lastPurchaseTokenFlow = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.LAST_PURCHASE_TOKEN]
    }
}