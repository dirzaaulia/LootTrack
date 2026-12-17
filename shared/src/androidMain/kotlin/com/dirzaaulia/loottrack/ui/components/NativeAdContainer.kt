package com.dirzaaulia.loottrack.ui.components

import android.content.Context
import android.graphics.Typeface
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView

internal class NativeAdContainer(context: Context) : FrameLayout(context) {
    private val nativeView = NativeAdView(context).apply { visibility = View.INVISIBLE }
    private val media = MediaView(context).apply {
        imageScaleType = ImageView.ScaleType.CENTER_CROP
        minimumWidth = context.adPixels(NativeAdTokens.MIN_MEDIA_SIZE)
        minimumHeight = context.adPixels(NativeAdTokens.MIN_MEDIA_SIZE)
    }
    private val badge = context.nativeAdBadge("")
    private val headline = context.nativeAdText().apply { setTypeface(Typeface.DEFAULT, Typeface.BOLD) }
    private val body = context.nativeAdText()
    private val callToAction = context.nativeAdCallToAction()

    private val rootLayout = LinearLayout(context)
    private val mediaFrame = FrameLayout(context)
    private val contentLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
    }

    private var boundAd: NativeAd? = null
    private var currentStyle: NativeAdStyle? = null

    init {
        val matchParent = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        addView(nativeView, matchParent)

        mediaFrame.addView(media, matchParent)
        mediaFrame.addView(badge)

        val padHorizontal = context.adPixels(NativeAdTokens.HORIZONTAL_PADDING)
        val padVertical = context.adPixels(NativeAdTokens.VERTICAL_PADDING)
        contentLayout.setPadding(padHorizontal, padVertical, padHorizontal, padVertical)

        val textGap = context.adPixels(NativeAdTokens.TEXT_GAP)

        val headlineParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = textGap / 2 }

        val bodyParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = textGap }

        contentLayout.addView(headline, headlineParams)
        contentLayout.addView(body, bodyParams)
        contentLayout.addView(callToAction)

        rootLayout.addView(mediaFrame)
        rootLayout.addView(contentLayout)

        nativeView.addView(rootLayout, matchParent)

        nativeView.headlineView = headline
        nativeView.bodyView = body
        nativeView.callToActionView = callToAction
    }

    private var isVerticalLayout: Boolean? = null

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)

        val heroThreshold = context.adPixels(NativeAdTokens.HERO_HEIGHT_THRESHOLD_DP)
        val targetVertical = (height >= heroThreshold) ||
            ((height > 0) && (width > 0) && (height > width * NativeAdTokens.VERTICAL_ASPECT_RATIO_THRESHOLD))

        if (isVerticalLayout != targetVertical) {
            isVerticalLayout = targetVertical
            if (targetVertical) {
                rootLayout.orientation = LinearLayout.VERTICAL
                val mediaHeight = (height * NativeAdTokens.HERO_MEDIA_HEIGHT_FRACTION).toInt()
                    .coerceAtLeast(context.adPixels(NativeAdTokens.MIN_MEDIA_SIZE))
                mediaFrame.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    mediaHeight,
                )
                contentLayout.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f,
                )
            } else {
                rootLayout.orientation = LinearLayout.HORIZONTAL
                val mediaWidth = context.adPixels(NativeAdTokens.MIN_MEDIA_SIZE)
                mediaFrame.layoutParams = LinearLayout.LayoutParams(
                    mediaWidth,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                contentLayout.layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    1f,
                )
            }
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    fun updateStyle(style: NativeAdStyle, attribution: String) {
        badge.text = attribution
        if (currentStyle == style) return
        currentStyle = style
        nativeView.setBackgroundColor(style.background)
        headline.setTextColor(style.foreground)
        headline.textSize = style.headlineSize
        body.setTextColor(style.secondary)
        body.textSize = style.bodySize

        val badgeDrawable = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = context.adPixels(NativeAdTokens.BADGE_CORNER_RADIUS_DP).toFloat()
            setColor(style.accent)
        }
        badge.background = badgeDrawable
        badge.setTextColor(style.onAccent)
        badge.textSize = style.labelSize

        val ctaDrawable = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = context.adPixels(NativeAdTokens.CTA_CORNER_RADIUS_DP).toFloat()
            setColor(style.accent)
        }
        callToAction.background = ctaDrawable
        callToAction.setTextColor(style.onAccent)
        callToAction.textSize = style.bodySize
    }

    fun bind(ad: NativeAd?) {
        if (ad == null) {
            nativeView.visibility = View.INVISIBLE
            boundAd = null
            return
        }
        if (boundAd === ad) return
        headline.setAsset(ad.headline)
        body.setAsset(ad.body ?: ad.advertiser)
        callToAction.setAsset(ad.callToAction)
        try {
            nativeView.registerNativeAd(ad, media)
            nativeView.visibility = View.VISIBLE
            boundAd = ad
        } catch (error: Exception) {
            nativeView.visibility = View.INVISIBLE
            Log.e(NativeAdTokens.TAG, "Native ad registration failed", error)
        }
    }
}

private fun TextView.setAsset(asset: String?) {
    text = asset
    visibility = if (asset.isNullOrBlank()) View.GONE else View.VISIBLE
}
