package com.fixmate.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Remembers which account is signed in (so the user stays logged in) and whether onboarding was seen. */
class DataStoreManager(private val context: Context) {
    companion object {
        val USER_ID_KEY = intPreferencesKey("session_user_id")
        val ONBOARDED_KEY = booleanPreferencesKey("onboarded")
    }

    suspend fun saveSession(userId: Int) {
        context.dataStore.edit { it[USER_ID_KEY] = userId }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.remove(USER_ID_KEY) }
    }

    suspend fun setOnboarded() {
        context.dataStore.edit { it[ONBOARDED_KEY] = true }
    }

    val sessionUserId: Flow<Int?> = context.dataStore.data.map { it[USER_ID_KEY] }
    val onboarded: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDED_KEY] ?: false }
}
