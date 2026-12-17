package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_badge_atl
import loottrack.shared.generated.resources.detail_limited_time
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LimitedTimeBadge() {
    val borderColor = StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_BADGE_BORDER)
    Surface(
        color = StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_BADGE_BG),
        shape = RoundedCornerShape(DetailTokens.badgeCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, borderColor),
    ) {
        val style = MaterialTheme.typography.labelSmall.copy(
            fontSize = DetailTokens.fontTiny,
            letterSpacing = DetailTokens.trackingWide,
        )
        Text(
            text = stringResource(Res.string.detail_limited_time),
            style = style,
            fontWeight = FontWeight.Bold,
            color = StitchColors.Pink300,
            modifier = Modifier.padding(DetailTokens.badgeHorizontalPadding, DetailTokens.badgeVerticalPadding),
        )
    }
}

@Composable
internal fun AllTimeLowBadge() {
    val borderColor = StitchColors.Amber400.copy(alpha = DetailTokens.ALPHA_BADGE_BORDER)
    Surface(
        color = StitchColors.Amber950.copy(alpha = DetailTokens.ALPHA_BADGE_BG),
        shape = RoundedCornerShape(DetailTokens.badgeCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, borderColor),
    ) {
        val style = MaterialTheme.typography.labelSmall.copy(
            fontSize = DetailTokens.fontTiny,
            letterSpacing = DetailTokens.trackingWide,
        )
        Text(
            text = stringResource(Res.string.detail_badge_atl),
            style = style,
            fontWeight = FontWeight.ExtraBold,
            color = StitchColors.Amber400,
            modifier = Modifier.padding(DetailTokens.badgeHorizontalPadding, DetailTokens.badgeVerticalPadding),
        )
    }
}
