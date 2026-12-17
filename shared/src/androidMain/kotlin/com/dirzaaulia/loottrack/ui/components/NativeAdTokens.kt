package com.dirzaaulia.loottrack.ui.components

import android.content.Context
import kotlin.math.roundToInt

internal object NativeAdTokens {
    const val TAG = "LootTrackAdMob"
    const val CACHE_LIFETIME_MS = 3_600_000L
    const val MAX_CACHE_SIZE = 5
    const val DEFAULT_CACHE_SIZE = 3
    const val HORIZONTAL_PADDING = 16
    const val VERTICAL_PADDING = 10
    const val BADGE_MARGIN = 12
    const val TEXT_GAP = 12
    const val BADGE_HORIZONTAL_PADDING = 8
    const val BADGE_VERTICAL_PADDING = 4
    const val MINIMUM_TOUCH_TARGET = 48
    const val MIN_MEDIA_SIZE = 120
    const val HERO_HEIGHT_THRESHOLD_DP = 150
    const val HERO_MEDIA_HEIGHT_FRACTION = 0.58f
    const val VERTICAL_ASPECT_RATIO_THRESHOLD = 0.9f
    const val BADGE_CORNER_RADIUS_DP = 6
    const val CTA_CORNER_RADIUS_DP = 8
}

internal fun Context.adPixels(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()
