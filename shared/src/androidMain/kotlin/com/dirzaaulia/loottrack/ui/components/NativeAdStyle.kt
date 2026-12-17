package com.dirzaaulia.loottrack.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb

internal data class NativeAdStyle(
    val background: Int,
    val foreground: Int,
    val accent: Int,
    val onAccent: Int,
    val secondary: Int,
    val headlineSize: Float,
    val bodySize: Float,
    val labelSize: Float,
)

@Composable
internal fun nativeAdStyle(): NativeAdStyle {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    return NativeAdStyle(
        background = colors.surface.toArgb(),
        foreground = colors.onSurface.toArgb(),
        accent = colors.primary.toArgb(),
        onAccent = colors.onPrimary.toArgb(),
        secondary = colors.onSurfaceVariant.toArgb(),
        headlineSize = typography.titleSmall.fontSize.value,
        bodySize = typography.bodySmall.fontSize.value,
        labelSize = typography.labelSmall.fontSize.value,
    )
}
