package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.AppCurrency

expect fun getSystemDefaultCurrency(): AppCurrency

expect class LegacyPreferenceStorage() {
    fun getString(key: String, defaultValue: String): String
}
