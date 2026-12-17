package com.dirzaaulia.loottrack.ui.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember

internal data class SplashMotion(
    val rotation: State<Float>,
    val scale: State<Float>,
    val alpha: State<Float>,
    val glow: State<Float>,
)

@Composable
internal fun rememberSplashMotion(enabled: Boolean): SplashMotion {
    if (!enabled) {
        return remember {
            SplashMotion(
                mutableFloatStateOf(0f),
                mutableFloatStateOf(1f),
                mutableFloatStateOf(1f),
                mutableFloatStateOf(0f),
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "splash")
    val rotation = transition.animateFloat(
        0f,
        SplashTokens.FULL_TURN,
        infiniteRepeatable(rotationFrames()),
        label = "cube rotation",
    )
    val scale = transition.animateFloat(1f, 1f, infiniteRepeatable(scaleFrames()), label = "cube squeeze")
    val alpha = transition.animateFloat(
        SplashTokens.DIM_ALPHA,
        1f,
        infiniteRepeatable(tween(SplashTokens.PULSE_MS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logo brightness",
    )
    val glow = transition.animateFloat(
        SplashTokens.GLOW_MIN_ALPHA,
        SplashTokens.GLOW_MAX_ALPHA,
        infiniteRepeatable(tween(SplashTokens.PULSE_MS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logo glow",
    )
    return remember(rotation, scale, alpha, glow) { SplashMotion(rotation, scale, alpha, glow) }
}

private fun rotationFrames() = keyframes<Float> {
    durationMillis = SplashTokens.LOOP_MS
    repeat(SplashTokens.TURN_COUNT) { turn ->
        val start = turn * SplashTokens.TURN_PERIOD_MS
        val angle = turn * SplashTokens.QUARTER_TURN
        angle at start using FastOutSlowInEasing
        (angle + SplashTokens.QUARTER_TURN) at (start + SplashTokens.TURN_DURATION_MS)
    }
    SplashTokens.FULL_TURN at SplashTokens.LOOP_MS
}

private fun scaleFrames() = keyframes<Float> {
    durationMillis = SplashTokens.LOOP_MS
    repeat(SplashTokens.TURN_COUNT) { turn ->
        val start = turn * SplashTokens.TURN_PERIOD_MS
        1f at start using FastOutSlowInEasing
        SplashTokens.SQUEEZED_SCALE at (start + SplashTokens.TURN_DURATION_MS / 2)
        1f at (start + SplashTokens.TURN_DURATION_MS)
    }
    1f at SplashTokens.LOOP_MS
}
