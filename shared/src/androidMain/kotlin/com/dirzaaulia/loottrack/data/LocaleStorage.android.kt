package com.dirzaaulia.loottrack.data

import android.content.Context
import com.dirzaaulia.loottrack.model.AppCurrency
import java.util.Locale

actual fun getSystemDefaultCurrency(): AppCurrency = currencyForRegion(Locale.getDefault().country)

private var appContext: Context? = null

fun initAndroidContext(context: Context) {
    appContext = context.applicationContext
}

fun getAndroidContext(): Context? = appContext

actual class LegacyPreferenceStorage actual constructor() {
    private val prefs by lazy {
        appContext?.getSharedPreferences("loottrack_prefs", Context.MODE_PRIVATE)
    }

    actual fun getString(key: String, defaultValue: String): String =
        prefs?.getString(key, defaultValue) ?: defaultValue
}
