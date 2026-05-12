package com.dwikyandhika0030.saham.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "saham_settings")

class SettingsDataStore(private val context: Context) {
    companion object {
        val CURRENCY_KEY     = stringPreferencesKey("currency")
        val DARK_MODE_KEY    = booleanPreferencesKey("dark_mode")
        val HIDE_BALANCE_KEY = booleanPreferencesKey("hide_balance")
    }

    val currency: Flow<String>  = context.dataStore.data.map { it[CURRENCY_KEY]     ?: "IDR" }
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { it[DARK_MODE_KEY]  ?: true }
    val isBalanceHidden: Flow<Boolean> = context.dataStore.data.map { it[HIDE_BALANCE_KEY] ?: false }

    suspend fun setCurrency(v: String)  = context.dataStore.edit { it[CURRENCY_KEY]     = v }
    suspend fun setDarkMode(v: Boolean) = context.dataStore.edit { it[DARK_MODE_KEY]    = v }
    suspend fun setHideBalance(v: Boolean) = context.dataStore.edit { it[HIDE_BALANCE_KEY] = v }
}