package com.dirzaaulia.loottrack.ui.adaptive

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowSizeClass {
    Compact,
    Medium,
    Expanded,
}

enum class DeviceFormFactor {
    CompactPhone,
    TallFlip,
    CompactCover,
    SquareFoldable,
    Tablet,
    DesktopOrWasm,
}

enum class AdaptiveNavigationLayout {
    BottomBar,
    NavigationRail,
    TopBar,
}

object ScreenMatrix {
    val SIDE_SHEET_BREAKPOINT = 600.dp
    val EXPANDED_BREAKPOINT = 840.dp
    val SIDEBAR_BREAKPOINT = 1150.dp
    val ULTRA_WIDE_BREAKPOINT = 1500.dp
    private const val SQUARE_MIN_RATIO = 0.80f
    private const val SQUARE_MAX_RATIO = 1.35f
    private const val TALL_FLIP_MAX_RATIO = 0.50f
    private const val COMPACT_DEAL_COLUMNS = 2
    private const val MEDIUM_DEAL_COLUMNS = 3
    private const val WIDE_DEAL_COLUMNS = 4
    private const val SINGLE_LIST_COLUMN = 1
    private const val TWO_LIST_COLUMNS = 2
    private const val THREE_LIST_COLUMNS = 3

    fun windowSizeClass(width: Dp): WindowSizeClass = when {
        width >= EXPANDED_BREAKPOINT -> WindowSizeClass.Expanded
        width >= SIDE_SHEET_BREAKPOINT -> WindowSizeClass.Medium
        else -> WindowSizeClass.Compact
    }

    fun formFactor(maxWidth: Dp, maxHeight: Dp, isWasm: Boolean): DeviceFormFactor {
        if (isWasm) return DeviceFormFactor.DesktopOrWasm
        val aspectRatio = if (maxHeight > 0.dp) maxWidth / maxHeight else 1f
        return when {
            maxWidth >= EXPANDED_BREAKPOINT -> DeviceFormFactor.Tablet

            maxWidth >= SIDE_SHEET_BREAKPOINT && aspectRatio in SQUARE_MIN_RATIO..SQUARE_MAX_RATIO ->
                DeviceFormFactor.SquareFoldable

            maxWidth >= SIDE_SHEET_BREAKPOINT -> DeviceFormFactor.Tablet

            maxWidth < 500.dp && maxHeight < 500.dp -> DeviceFormFactor.CompactCover

            maxWidth < SIDE_SHEET_BREAKPOINT && aspectRatio < TALL_FLIP_MAX_RATIO -> DeviceFormFactor.TallFlip

            else -> DeviceFormFactor.CompactPhone
        }
    }

    fun isSideSheetPreferred(maxWidth: Dp, maxHeight: Dp, isWasm: Boolean): Boolean {
        if (isWasm && maxWidth >= SIDE_SHEET_BREAKPOINT) return true
        return when (formFactor(maxWidth, maxHeight, isWasm)) {
            DeviceFormFactor.SquareFoldable,
            DeviceFormFactor.Tablet,
            DeviceFormFactor.DesktopOrWasm,
            -> true

            DeviceFormFactor.CompactPhone,
            DeviceFormFactor.TallFlip,
            DeviceFormFactor.CompactCover,
            -> maxWidth >= SIDE_SHEET_BREAKPOINT
        }
    }

    fun isWideChrome(maxWidth: Dp): Boolean = windowSizeClass(maxWidth) == WindowSizeClass.Expanded

    fun isSidebarVisible(maxWidth: Dp): Boolean = maxWidth > SIDEBAR_BREAKPOINT

    fun navigationLayout(maxWidth: Dp, maxHeight: Dp, isWasm: Boolean): AdaptiveNavigationLayout {
        if (maxWidth >= EXPANDED_BREAKPOINT) return AdaptiveNavigationLayout.TopBar
        val form = formFactor(maxWidth, maxHeight, isWasm)
        return when (form) {
            DeviceFormFactor.SquareFoldable,
            DeviceFormFactor.Tablet,
            -> AdaptiveNavigationLayout.NavigationRail

            else -> AdaptiveNavigationLayout.BottomBar
        }
    }

    fun dealColumns(maxWidth: Dp, maxHeight: Dp, isWasm: Boolean): Int {
        if (maxWidth > ULTRA_WIDE_BREAKPOINT) return WIDE_DEAL_COLUMNS
        return when (formFactor(maxWidth, maxHeight, isWasm)) {
            DeviceFormFactor.CompactCover -> SINGLE_LIST_COLUMN

            DeviceFormFactor.CompactPhone,
            DeviceFormFactor.TallFlip,
            DeviceFormFactor.SquareFoldable,
            -> COMPACT_DEAL_COLUMNS

            DeviceFormFactor.Tablet,
            DeviceFormFactor.DesktopOrWasm,
            -> if (windowSizeClass(maxWidth) == WindowSizeClass.Expanded) {
                MEDIUM_DEAL_COLUMNS
            } else {
                COMPACT_DEAL_COLUMNS
            }
        }
    }

    fun listColumns(maxWidth: Dp, maxHeight: Dp, isWasm: Boolean): Int {
        if (maxWidth > ULTRA_WIDE_BREAKPOINT) return THREE_LIST_COLUMNS
        return when (formFactor(maxWidth, maxHeight, isWasm)) {
            DeviceFormFactor.CompactPhone,
            DeviceFormFactor.TallFlip,
            DeviceFormFactor.CompactCover,
            -> SINGLE_LIST_COLUMN

            DeviceFormFactor.SquareFoldable,
            DeviceFormFactor.Tablet,
            DeviceFormFactor.DesktopOrWasm,
            -> if (windowSizeClass(maxWidth) == WindowSizeClass.Expanded) {
                TWO_LIST_COLUMNS
            } else {
                SINGLE_LIST_COLUMN
            }
        }
    }
}
