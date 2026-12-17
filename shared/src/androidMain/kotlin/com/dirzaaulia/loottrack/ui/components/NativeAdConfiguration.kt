package com.dirzaaulia.loottrack.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.RequestConfiguration
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

private const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
private const val RELEASE_APP_ID = "ca-app-pub-6717632447198427~5793376945"
private const val TEST_AD_UNIT = "ca-app-pub-3940256099942544/2247696110"
private const val RELEASE_AD_UNIT = "ca-app-pub-6717632447198427/6575141423"

internal val Context.nativeAdUnitId: String
    get() = if (isDebugApplication) TEST_AD_UNIT else RELEASE_AD_UNIT

private val Context.isDebugApplication: Boolean
    get() = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

@RequiresPermission(Manifest.permission.INTERNET)
suspend fun initializeLootTrackAds(context: Context, dispatcher: CoroutineDispatcher) {
    val application = context.applicationContext
    withContext(dispatcher) {
        val appId = if (application.isDebugApplication) TEST_APP_ID else RELEASE_APP_ID
        try {
            if (application.isDebugApplication) {
                val requestConfig = RequestConfiguration.Builder()
                    .setTestDeviceIds(listOf("F5C87B4B7817F916D8EF78DB8E45B55D"))
                    .build()
                MobileAds.setRequestConfiguration(requestConfig)
            }
            MobileAds.initialize(application, InitializationConfig.Builder(appId).build()) {
                Log.d(NativeAdTokens.TAG, "Ad SDK initialized successfully for appId: $appId")
                if (!isAdsDisabledGlobal) NativeAdPreloader.preload(application.nativeAdUnitId)
            }
        } catch (error: Exception) {
            Log.e(NativeAdTokens.TAG, "Ad SDK initialization failed", error)
        }
    }
}
