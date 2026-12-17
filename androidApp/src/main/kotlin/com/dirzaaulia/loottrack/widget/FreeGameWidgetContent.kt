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
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.dirzaaulia.loottrack.R

@Composable
internal fun FreeGameWidgetVertical(state: FreeGameWidgetState) {
    val game = state.game ?: return
    Column(GlanceModifier.fillMaxSize()) {
        if (LocalSize.current.height >= FreeGameWidgetTokens.expandedHeight) {
            FreeGameWidgetImage(state, GlanceModifier.fillMaxWidth().defaultWeight())
            Spacer(GlanceModifier.height(FreeGameWidgetTokens.spacing))
        }
        FreeGameWidgetTexts(game, GlanceModifier.fillMaxWidth())
    }
}

@Composable
internal fun FreeGameWidgetHorizontal(state: FreeGameWidgetState) {
    val game = state.game ?: return
    Row(GlanceModifier.fillMaxSize()) {
        FreeGameWidgetTexts(game, GlanceModifier.defaultWeight())
        if (LocalSize.current.width >= FreeGameWidgetTokens.titleMinimumWidth) {
            Spacer(GlanceModifier.width(FreeGameWidgetTokens.spacing))
            FreeGameWidgetImage(
                state,
                GlanceModifier.fillMaxHeight().width(FreeGameWidgetTokens.imageWidth),
            )
        }
    }
}

@Composable
internal fun FreeGameWidgetEmpty() {
    val context = LocalContext.current
    Column(GlanceModifier.fillMaxSize().padding(FreeGameWidgetTokens.padding)) {
        Text(
            context.getString(R.string.free_game_widget_empty),
            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = FreeGameWidgetTokens.primaryText),
        )
        Text(
            context.getString(R.string.free_game_widget_empty_hint),
            style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant),
        )
    }
}
