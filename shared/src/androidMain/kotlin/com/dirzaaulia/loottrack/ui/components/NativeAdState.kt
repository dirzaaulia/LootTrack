package com.dirzaaulia.loottrack.ui.components

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

@Composable
internal fun rememberNativeAd(adUnitId: String): State<NativeAd?> {
    val state = remember(adUnitId) { mutableStateOf<NativeAd?>(null) }
    DisposableEffect(adUnitId) {
        var disposed = false
        NativeAdPreloader.pollOrLoadAd(
            adUnitId = adUnitId,
            onAdReady = { ad ->
                if (disposed) {
                    ad.destroy()
                } else {
                    state.value?.destroy()
                    state.value = ad
                }
            },
            onAdFailed = { error -> Log.w(NativeAdTokens.TAG, "Native ad load failed: ${error.code}") },
        )
        onDispose {
            disposed = true
            state.value?.destroy()
            state.value = null
        }
    }
    return state
}
