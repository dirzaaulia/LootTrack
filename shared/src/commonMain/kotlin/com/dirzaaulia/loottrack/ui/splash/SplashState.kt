package com.dirzaaulia.loottrack.ui.splash

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@Composable
internal fun rememberSplashVisibility(isDataReady: Boolean, onFinish: () -> Unit): MutableTransitionState<Boolean> {
    val visibility = remember { MutableTransitionState(true) }
    var minimumElapsed by remember { mutableStateOf(false) }
    val finish by rememberUpdatedState(onFinish)
    LaunchedEffect(Unit) {
        delay(SplashTokens.MINIMUM_DURATION_MS)
        minimumElapsed = true
    }
    LaunchedEffect(minimumElapsed, isDataReady) {
        if (minimumElapsed && isDataReady) visibility.targetState = false
    }
    LaunchedEffect(visibility) {
        snapshotFlow { visibility.isIdle && !visibility.currentState }.first { it }
        finish()
    }
    return visibility
}

@Composable
internal fun rememberSplashMotionEnabled(): Boolean {
    var motionExpired by remember { mutableStateOf(false) }
    val durationScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor
    LaunchedEffect(Unit) {
        delay(SplashTokens.MOTION_DURATION_MS)
        motionExpired = true
    }
    return !motionExpired && durationScale != 0f
}
