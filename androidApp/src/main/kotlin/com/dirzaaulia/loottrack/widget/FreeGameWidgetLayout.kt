/*
 * Adapted from Android Open Source Project Glance canonical layouts.
 * Copyright 2023 The Android Open Source Project
 * Licensed under the Apache License, Version 2.0.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package com.dirzaaulia.loottrack.widget

import androidx.compose.runtime.Composable
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.Scaffold
import androidx.glance.layout.padding

@Composable
internal fun FreeGameWidgetLayout(state: FreeGameWidgetState) {
    val context = LocalContext.current
    val size = LocalSize.current
    val showTitle = size.height >= FreeGameWidgetTokens.titleBarMinimumHeight
    Scaffold(
        modifier = GlanceModifier.clickable(actionStartActivity(context.freeGamesIntent()))
            .padding(bottom = FreeGameWidgetTokens.padding),
        horizontalPadding = FreeGameWidgetTokens.padding,
        backgroundColor = GlanceTheme.colors.widgetBackground,
        titleBar = if (showTitle) {
            { FreeGameWidgetTitleBar() }
        } else {
            null
        },
    ) {
        if (state.game == null) {
            FreeGameWidgetEmpty()
        } else if (size.height >= size.width) {
            FreeGameWidgetVertical(state)
        } else {
            FreeGameWidgetHorizontal(state)
        }
    }
}
