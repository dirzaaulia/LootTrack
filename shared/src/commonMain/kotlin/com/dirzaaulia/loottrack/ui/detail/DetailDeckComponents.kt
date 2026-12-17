package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.model.SteamDeckStatus
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_alert_active
import loottrack.shared.generated.resources.detail_deck_playable
import loottrack.shared.generated.resources.detail_deck_unsupported
import loottrack.shared.generated.resources.detail_deck_verified
import loottrack.shared.generated.resources.detail_target
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    subtitleColor: Color = StitchColors.TextMuted,
) {
    Surface(
        color = StitchColors.SurfaceCard.copy(alpha = DetailTokens.ALPHA_CARD_METRIC),
        shape = RoundedCornerShape(DetailTokens.metricCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, StitchColors.PurpleBorderMedium),
        modifier = modifier,
    ) {
        val pad = Modifier.padding(DetailTokens.metricHorizontalPadding, DetailTokens.metricVerticalPadding)
        Column(modifier = pad, verticalArrangement = Arrangement.spacedBy(DetailTokens.metricTextSpacing)) {
            val titleStyle = MaterialTheme.typography.labelSmall.copy(
                fontSize = DetailTokens.fontTiny,
                letterSpacing = DetailTokens.trackingWide,
            )
            Text(title, style = titleStyle, color = StitchColors.TextMuted, fontWeight = FontWeight.SemiBold)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = DetailTokens.fontBody),
                fontWeight = FontWeight.Bold,
                color = StitchColors.Slate100,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontTiny),
                color = subtitleColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HeroBadgesRow(deckStatus: SteamDeckStatus?) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(DetailTokens.badgeSpacing),
        verticalArrangement = Arrangement.spacedBy(DetailTokens.badgeSpacing),
        modifier = Modifier.padding(top = DetailTokens.pillVerticalPadding),
    ) {
        DeckStatusPill(deckStatus)
    }
}

@Composable
private fun DeckStatusPill(deckStatus: SteamDeckStatus?) {
    val label = when (deckStatus) {
        SteamDeckStatus.Verified -> stringResource(Res.string.detail_deck_verified)
        SteamDeckStatus.Unsupported -> stringResource(Res.string.detail_deck_unsupported)
        SteamDeckStatus.Playable, SteamDeckStatus.Unknown, null -> stringResource(Res.string.detail_deck_playable)
    }
    val borderColor = StitchColors.NeonEmerald.copy(alpha = DetailTokens.ALPHA_EMERALD_BORDER)
    Surface(
        color = StitchColors.Slate900.copy(alpha = DetailTokens.ALPHA_DARK_CHIP),
        shape = RoundedCornerShape(DetailTokens.badgeCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, borderColor),
    ) {
        val pad = Modifier.padding(DetailTokens.badgeHorizontalPadding, DetailTokens.badgeVerticalPadding)
        Row(pad, Arrangement.spacedBy(DetailTokens.badgeSpacing), Alignment.CenterVertically) {
            CheckmarkIcon(modifier = Modifier.size(DetailTokens.deckIconSize))
            Text(
                text = label,
                color = StitchColors.NeonEmerald,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontBadge),
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
internal fun DetailAlertStatus(alert: SavedAlert?, formatPrice: (String) -> String) {
    val borderColor = StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_BADGE_BORDER)
    Surface(
        color = StitchColors.SurfaceCard.copy(alpha = DetailTokens.ALPHA_CARD_METRIC),
        shape = RoundedCornerShape(DetailTokens.metricCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, borderColor),
        modifier = Modifier.fillMaxWidth(),
    ) {
        val pad = Modifier.padding(DetailTokens.storeCardCompactHorizontalPadding, DetailTokens.metricVerticalPadding)
        Row(pad, Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.detail_alert_active),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontBadge),
                fontWeight = FontWeight.SemiBold,
                color = StitchColors.NeonPink,
            )
            if (alert != null) {
                Text(
                    text = stringResource(Res.string.detail_target, formatPrice(alert.targetPriceUsd)),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontBadge),
                    color = StitchColors.TextPurpleSub,
                )
            }
        }
    }
}
