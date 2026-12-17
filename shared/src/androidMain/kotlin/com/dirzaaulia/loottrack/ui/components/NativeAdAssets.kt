package com.dirzaaulia.loottrack.ui.components

import android.content.Context
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

internal fun Context.nativeAdText(): TextView = TextView(this).apply {
    setSingleLine(true)
    ellipsize = TextUtils.TruncateAt.END
}

internal fun Context.nativeAdBadge(label: String): TextView = nativeAdText().apply {
    text = label
    setTypeface(Typeface.DEFAULT, Typeface.BOLD)
    val horizontal = adPixels(NativeAdTokens.BADGE_HORIZONTAL_PADDING)
    val vertical = adPixels(NativeAdTokens.BADGE_VERTICAL_PADDING)
    setPadding(horizontal, vertical, horizontal, vertical)
    layoutParams = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        Gravity.TOP or Gravity.START,
    ).apply {
        val margin = adPixels(NativeAdTokens.BADGE_MARGIN)
        setMargins(margin, margin, 0, 0)
    }
}

internal fun Context.nativeAdCallToAction(): TextView = nativeAdText().apply {
    gravity = Gravity.CENTER
    minHeight = adPixels(NativeAdTokens.MINIMUM_TOUCH_TARGET)
    minWidth = adPixels(NativeAdTokens.MINIMUM_TOUCH_TARGET)
    val horizontal = adPixels(NativeAdTokens.HORIZONTAL_PADDING)
    setPadding(horizontal, 0, horizontal, 0)
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    )
}

internal fun Context.nativeAdBottomRow(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    val horizontal = adPixels(NativeAdTokens.HORIZONTAL_PADDING)
    val vertical = adPixels(NativeAdTokens.VERTICAL_PADDING)
    setPadding(horizontal, vertical, horizontal, vertical)
    layoutParams = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        Gravity.BOTTOM,
    )
}
