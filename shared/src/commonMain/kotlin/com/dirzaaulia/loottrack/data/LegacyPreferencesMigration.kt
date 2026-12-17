package com.dirzaaulia.loottrack.data

import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey

internal class LegacyPreferencesMigration(private val legacy: LegacyPreferenceStorage) : DataMigration<Preferences> {
    private val marker = stringPreferencesKey("legacy_preferences_migrated")

    override suspend fun shouldMigrate(currentData: Preferences): Boolean = currentData[marker] != "1"

    override suspend fun migrate(currentData: Preferences): Preferences = currentData.toMutablePreferences().apply {
        for (key in listOf("selected_currency", "user_email", "saved_alerts_json")) {
            val value = legacy.getString(key, "")
            if (value.isNotEmpty()) this[stringPreferencesKey(key)] = value
        }
        this[marker] = "1"
    }.toPreferences()

    override suspend fun cleanUp() = Unit
}
