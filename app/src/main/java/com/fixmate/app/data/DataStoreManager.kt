package com.fixmate.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Persists the logged-in portal (and the pro's trade) plus whether onboarding was seen. */
class DataStoreManager(private val context: Context) {
    companion object {
        val ROLE_KEY = stringPreferencesKey("user_role")
        val TRADE_KEY = stringPreferencesKey("pro_trade")
        val ONBOARDED_KEY = booleanPreferencesKey("onboarded")
    }

    suspend fun saveRole(role: String, trade: String = "") {
        context.dataStore.edit { it[ROLE_KEY] = role; it[TRADE_KEY] = trade }
    }

    suspend fun setOnboarded() {
        context.dataStore.edit { it[ONBOARDED_KEY] = true }
    }

    val getRole: Flow<String?> = context.dataStore.data.map { it[ROLE_KEY] }
    val getTrade: Flow<String?> = context.dataStore.data.map { it[TRADE_KEY] }
    val onboarded: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDED_KEY] ?: false }
}
