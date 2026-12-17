package com.dirzaaulia.loottrack.ui.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SplashScreen(onFinish: () -> Unit, modifier: Modifier = Modifier, isDataReady: Boolean = true) {
    val visibility = rememberSplashVisibility(isDataReady, onFinish)
    AnimatedVisibility(
        visibleState = visibility,
        modifier = modifier,
        enter = fadeIn(tween(SplashTokens.ENTER_MS, easing = LinearOutSlowInEasing)) +
            scaleIn(
                initialScale = SplashTokens.ENTER_SCALE,
                animationSpec = tween(SplashTokens.ENTER_MS, easing = LinearOutSlowInEasing),
            ),
        exit = fadeOut(tween(SplashTokens.EXIT_MS, easing = FastOutLinearInEasing)) +
            scaleOut(
                targetScale = SplashTokens.EXIT_SCALE,
                animationSpec = tween(SplashTokens.EXIT_MS, easing = FastOutLinearInEasing),
            ),
    ) {
        SplashContent(rememberSplashMotion(rememberSplashMotionEnabled()))
    }
}
