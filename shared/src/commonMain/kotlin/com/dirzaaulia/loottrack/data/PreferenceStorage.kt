package com.dirzaaulia.loottrack.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dirzaaulia.loottrack.model.AppCurrency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class AlertSettings(val currency: AppCurrency = getSystemDefaultCurrency(), val email: String = "")

class PreferenceStorage(private val store: DataStore<Preferences>) {
    val settings: Flow<AlertSettings> = store.data.map { values ->
        AlertSettings(
            currency = values[stringPreferencesKey("selected_currency")]?.let(AppCurrency::fromCode)
                ?: getSystemDefaultCurrency(),
            email = values[stringPreferencesKey("user_email")].orEmpty(),
        )
    }

    fun observeString(key: String, defaultValue: String): Flow<String> =
        store.data.map { it[stringPreferencesKey(key)] ?: defaultValue }

    suspend fun getString(key: String, defaultValue: String): String =
        store.data.first()[stringPreferencesKey(key)] ?: defaultValue

    suspend fun saveString(key: String, value: String) {
        store.edit { it[stringPreferencesKey(key)] = value }
    }

    fun observeBoolean(key: String, defaultValue: Boolean): Flow<Boolean> =
        store.data.map { it[androidx.datastore.preferences.core.booleanPreferencesKey(key)] ?: defaultValue }

    suspend fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        store.data.first()[androidx.datastore.preferences.core.booleanPreferencesKey(key)] ?: defaultValue

    suspend fun saveBoolean(key: String, value: Boolean) {
        store.edit { it[androidx.datastore.preferences.core.booleanPreferencesKey(key)] = value }
    }
}
