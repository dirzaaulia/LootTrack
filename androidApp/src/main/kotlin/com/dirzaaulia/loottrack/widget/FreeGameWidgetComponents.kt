/*
 * Adapted from Android Open Source Project Glance canonical layouts.
 * Copyright 2023 The Android Open Source Project
 * Licensed under the Apache License, Version 2.0.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package com.dirzaaulia.loottrack.widget

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.components.TitleBar
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.dirzaaulia.loottrack.R
import com.dirzaaulia.loottrack.model.Giveaway

@Composable
internal fun FreeGameWidgetTitleBar() {
    val context = LocalContext.current
    TitleBar(
        startIcon = ImageProvider(R.drawable.ic_free_games),
        title = if (LocalSize.current.width >= FreeGameWidgetTokens.titleMinimumWidth) {
            context.getString(R.string.free_game_widget_name)
        } else {
            ""
        },
        iconColor = GlanceTheme.colors.primary,
        textColor = GlanceTheme.colors.onSurface,
        actions = {
            CircleIconButton(
                imageProvider = ImageProvider(R.drawable.ic_widget_refresh),
                contentDescription = context.getString(R.string.free_game_widget_refresh),
                contentColor = GlanceTheme.colors.secondary,
                backgroundColor = null,
                onClick = actionRunCallback<FreeGameRefreshAction>(),
            )
        },
    )
}

@Composable
internal fun FreeGameWidgetTexts(game: Giveaway, modifier: GlanceModifier = GlanceModifier) {
    val context = LocalContext.current
    Column(modifier.padding(vertical = FreeGameWidgetTokens.compactSpacing)) {
        Text(
            context.getString(R.string.free_game_widget_attribution),
            style = TextStyle(color = GlanceTheme.colors.secondary, fontSize = FreeGameWidgetTokens.secondaryText),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(FreeGameWidgetTokens.compactSpacing))
        Text(
            game.title,
            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = FreeGameWidgetTokens.primaryText),
            maxLines = 2,
        )
        if (LocalSize.current.height >= FreeGameWidgetTokens.expandedHeight) {
            FreeGameClaimButton(game)
        }
    }
}

@Composable
private fun FreeGameClaimButton(game: Giveaway) {
    val context = LocalContext.current
    Button(
        text = context.getString(R.string.free_game_widget_claim),
        onClick = actionStartActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(game.claimUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        ),
        modifier = GlanceModifier.fillMaxWidth().height(FreeGameWidgetTokens.minimumTouchTarget),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = GlanceTheme.colors.primary,
            contentColor = GlanceTheme.colors.onPrimary,
        ),
    )
}

@Composable
internal fun FreeGameWidgetImage(state: FreeGameWidgetState, modifier: GlanceModifier = GlanceModifier) {
    Image(
        provider = state.cover?.let(::ImageProvider) ?: ImageProvider(R.drawable.ic_free_games),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.cornerRadius(FreeGameWidgetTokens.pictureRadius),
    )
}
