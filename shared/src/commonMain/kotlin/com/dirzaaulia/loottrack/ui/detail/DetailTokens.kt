package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object StitchColors {
    val Midnight = Color(0xFF0B0A17)
    val Surface = Color(0xFF131126)
    val SurfaceCard = Color(0xFF1A1736)
    val SurfaceElevated = Color(0xFF221E45)
    val NeonPink = Color(0xFFFF1475)
    val Rose400 = Color(0xFFFB7185)
    val RoseGradientEnd = Color(0xFFE11D48)
    val Pink300 = Color(0xFFF9A8D4)
    val Pink400 = Color(0xFFF472B6)
    val Pink800 = Color(0xFF9D174D)
    val Pink950 = Color(0xFF500724)
    val NeonEmerald = Color(0xFF10B981)
    val NeonViolet = Color(0xFF8B5CF6)
    val Purple300 = Color(0xFFD8B4FE)
    val Purple400 = Color(0xFFC084FC)
    val Purple500 = Color(0xFFA855F7)
    val Purple700 = Color(0xFF7E22CE)
    val Purple800 = Color(0xFF6B21A8)
    val Purple900 = Color(0xFF581C87)
    val Purple950 = Color(0xFF3B0764)
    val PurpleBorder = Color(0x33A855F7)
    val PurpleBorderMedium = Color(0x26A855F7)
    val PurpleBorderSubtle = Color(0x1AA855F7)
    val PurpleBorderStrong = Color(0x4DA855F7)
    val Slate100 = Color(0xFFF1F5F9)
    val Slate200 = Color(0xFFE2E8F0)
    val Slate300 = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
    val Slate600 = Color(0xFF475569)
    val Slate900 = Color(0xFF0F172A)
    val TextPurpleSub = Color(0xFFD8B4FE)
    val Amber400 = Color(0xFFFBBF24)
    val Amber950 = Color(0xFF451A03)
}

internal object DetailTokens {
    val compactSpacing = 4.dp
    val loadingHeight = 160.dp

    val sheetCornerRadius = 32.dp
    val borderThin = 1.dp
    val headerTopPadding = 8.dp
    val headerBottomPadding = 6.dp
    val headerHorizontalPadding = 20.dp
    val dragHandleWidth = 44.dp
    val dragHandleHeight = 4.dp
    val dragHandleBottomMargin = 6.dp
    val statusDotSize = 8.dp
    val sectionDotSize = 6.dp
    val headerSpacing = 8.dp
    val pillHorizontalPadding = 8.dp
    val pillVerticalPadding = 2.dp
    val closeHorizontalPadding = 10.dp
    val closeVerticalPadding = 3.dp

    val contentHorizontalPadding = 16.dp
    val contentVerticalPadding = 8.dp
    val contentSpacing = 8.dp

    val heroCornerRadius = 12.dp
    val heroBannerHeight = 228.dp
    val heroBannerContentTop = 124.dp
    val heroFloatingTopPadding = 12.dp
    val heroPadding = 12.dp
    val heroRowSpacing = 12.dp
    val heroSectionSpacing = 8.dp
    val heroTitleLineHeight = 24.sp
    val heroCoverWidth = 48.dp
    val heroCoverHeight = 64.dp
    val heroCoverCorner = 8.dp
    val heroGlowRadius = 144.dp
    val badgeCornerRadius = 4.dp
    val badgeHorizontalPadding = 6.dp
    val badgeVerticalPadding = 2.dp
    val badgeSpacing = 4.dp
    val deckIconSize = 12.dp

    val metricGridSpacing = 6.dp
    val metricCornerRadius = 8.dp
    val metricHorizontalPadding = 8.dp
    val metricVerticalPadding = 6.dp
    val metricTextSpacing = 2.dp

    val storeSectionSpacing = 6.dp
    val storeHeaderPadding = 4.dp
    val storeCardCornerRadius = 8.dp
    val storeCardFeaturedPadding = 8.dp
    val storeCardCompactHorizontalPadding = 10.dp
    val storeCardCompactVerticalPadding = 6.dp
    val storeCheckSize = 16.dp
    val storeRightSpacing = 8.dp

    val utilityGridSpacing = 8.dp
    val utilityTopPadding = 2.dp
    val utilityCornerRadius = 8.dp
    val utilityVerticalPadding = 7.dp
    val utilityHorizontalPadding = 8.dp
    val utilityIconSize = 13.dp
    val utilityIconSpacing = 6.dp

    val footerHorizontalPadding = 12.dp
    val footerTopPadding = 12.dp
    val footerBottomPadding = 16.dp
    val footerSpacing = 8.dp
    val ctaHeight = 40.dp
    val ctaCornerRadius = 12.dp
    val bellIconSize = 16.dp
    val externalIconSize = 14.dp

    val fontMicro = 8.sp
    val fontTiny = 9.sp
    val fontBadge = 10.sp
    val fontSmall = 11.sp
    val fontBody = 12.sp
    val fontStoreFeaturedPrice = 14.sp
    val fontHeroTitle = 19.sp
    val fontHeroPrice = 24.sp
    val trackingTight = (-0.3).sp
    val trackingWide = 0.6.sp
    val trackingWider = 0.8.sp

    const val HERO_BANNER_STOP_CLEAR = 0.38f
    const val HERO_BANNER_STOP_FADE = 0.72f
    const val HERO_BANNER_SCRIM_MID = 0.68f
    const val HERO_BANNER_TOP_SCRIM = 0.52f
    const val ALPHA_GLOW_PINK = 0.15f
    const val ALPHA_GLOW_VIOLET = 0.20f
    const val ALPHA_BADGE_BG = 0.20f
    const val ALPHA_BADGE_BORDER = 0.40f
    const val ALPHA_DARK_CHIP = 0.90f
    const val ALPHA_HANDLE = 0.70f
    const val ALPHA_SUBTEXT = 0.80f
    const val ALPHA_CARD_FEATURED = 0.95f
    const val ALPHA_CARD_METRIC = 0.90f
    const val ALPHA_CARD_DISCOUNT = 0.80f
    const val ALPHA_CARD_RETAIL = 0.60f
    const val ALPHA_FOOTER = 0.95f
    const val ALPHA_BORDER_DIVIDER = 0.40f
    const val ALPHA_HEADER_BORDER = 0.30f
    const val ALPHA_EMERALD_BORDER = 0.30f
    const val ALPHA_GLOW_BORDER = 0.50f
    const val ALPHA_COVER_GRADIENT = 0.92f
    const val TIME_SUBSTRING_START = 11
    const val TIME_SUBSTRING_END = 16
}
