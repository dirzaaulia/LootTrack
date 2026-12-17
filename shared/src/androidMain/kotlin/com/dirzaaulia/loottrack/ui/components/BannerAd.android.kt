package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.ad_attribution
import org.jetbrains.compose.resources.stringResource

actual val nativeAdsSupported: Boolean = true

@Composable
actual fun BannerAd(modifier: Modifier) {
    if (isAdsDisabledGlobal) {
        Box(modifier)
        return
    }
    val ad by rememberNativeAd(LocalContext.current.nativeAdUnitId)
    val style = nativeAdStyle()
    val attribution = stringResource(Res.string.ad_attribution)
    AndroidView(
        modifier = modifier.fillMaxSize().clipToBounds(),
        factory = { NativeAdContainer(it) },
        update = { view ->
            view.updateStyle(style, attribution)
            view.bind(ad)
        },
    )
}
