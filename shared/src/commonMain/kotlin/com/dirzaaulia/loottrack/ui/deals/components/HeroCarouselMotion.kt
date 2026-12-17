package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
internal fun HeroRotation(enabled: Boolean, playing: Boolean, onAdvance: () -> Unit, onDisable: () -> Unit) {
    val advance by rememberUpdatedState(onAdvance)
    val disable by rememberUpdatedState(onDisable)
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor
    LaunchedEffect(enabled, playing, scale) {
        if (!enabled) {
            disable()
            return@LaunchedEffect
        }
        if (!playing || scale == 0f) return@LaunchedEffect
        while (isActive) {
            delay(DealCardTokens.CAROUSEL_INTERVAL_MS)
            advance()
        }
    }
}
