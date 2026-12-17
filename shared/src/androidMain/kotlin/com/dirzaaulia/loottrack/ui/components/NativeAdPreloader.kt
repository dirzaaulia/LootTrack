package com.dirzaaulia.loottrack.ui.components

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest

/** Cache ownership, callbacks and ad destruction are serialized on the main thread. */
object NativeAdPreloader {
    private data class CachedAd(val ad: NativeAd, val loadedAt: Long = SystemClock.elapsedRealtime())

    private val handler = Handler(Looper.getMainLooper())
    private val cache = ArrayDeque<CachedAd>()
    private var isPreloading = false
    private var generation = 0

    fun preload(adUnitId: String, desiredCacheSize: Int = NativeAdTokens.DEFAULT_CACHE_SIZE) {
        onMain {
            fillCache(adUnitId, desiredCacheSize.coerceIn(1, NativeAdTokens.MAX_CACHE_SIZE))
        }
    }

    fun pollOrLoadAd(adUnitId: String, onAdReady: (NativeAd) -> Unit, onAdFailed: (LoadAdError) -> Unit = {}) {
        onMain {
            removeExpired()
            val cached = cache.removeFirstOrNull()
            if (cached != null) {
                onAdReady(cached.ad)
                fillCache(adUnitId, NativeAdTokens.DEFAULT_CACHE_SIZE)
            } else {
                val requestGeneration = generation
                load(adUnitId, { ad ->
                    if (generation == requestGeneration) {
                        onAdReady(ad)
                        fillCache(adUnitId, NativeAdTokens.DEFAULT_CACHE_SIZE)
                    } else {
                        ad.destroy()
                    }
                }, onAdFailed)
            }
        }
    }

    fun clear() {
        onMain {
            generation++
            isPreloading = false
            while (cache.isNotEmpty()) cache.removeFirst().ad.destroy()
        }
    }

    private fun fillCache(adUnitId: String, target: Int) {
        removeExpired()
        if (isPreloading || cache.size >= target) return
        isPreloading = true
        val requestGeneration = generation
        load(
            adUnitId,
            onReady = { ad ->
                if (generation == requestGeneration) {
                    cache.addLast(CachedAd(ad))
                    isPreloading = false
                    fillCache(adUnitId, target)
                } else {
                    ad.destroy()
                }
            },
            onFailure = { error ->
                if (generation == requestGeneration) isPreloading = false
                Log.w(NativeAdTokens.TAG, "Preload failed: ${error.code} - ${error.message}")
            },
        )
    }

    private fun load(adUnitId: String, onReady: (NativeAd) -> Unit, onFailure: (LoadAdError) -> Unit) {
        val request = NativeAdRequest.Builder(adUnitId, listOf(NativeAd.NativeAdType.NATIVE)).build()
        NativeAdLoader.load(
            request,
            object : NativeAdLoaderCallback {
                override fun onNativeAdLoaded(nativeAd: NativeAd) {
                    onMain { onReady(nativeAd) }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    onMain { onFailure(adError) }
                }
            },
        )
    }

    private fun removeExpired() {
        val now = SystemClock.elapsedRealtime()
        while (cache.firstOrNull()?.let { now - it.loadedAt >= NativeAdTokens.CACHE_LIFETIME_MS } == true) {
            cache.removeFirst().ad.destroy()
        }
    }

    private fun onMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) action() else handler.post { action() }
    }
}
