@file:OptIn(ExperimentalWasmJsInterop::class)

package com.dirzaaulia.loottrack.data

import com.dirzaaulia.loottrack.model.AppCurrency
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsException
import kotlinx.browser.window

actual fun getSystemDefaultCurrency(): AppCurrency = try {
    currencyForLanguageTag(window.navigator.language)
} catch (_: JsException) {
    AppCurrency.IDR
}

actual class LegacyPreferenceStorage actual constructor() {
    actual fun getString(key: String, defaultValue: String): String = try {
        window.localStorage.getItem(key) ?: defaultValue
    } catch (_: JsException) {
        // Private browsing or a denied storage policy must not block legacy migration.
        defaultValue
    }
}
