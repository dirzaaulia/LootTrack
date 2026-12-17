package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.dirzaaulia.loottrack.model.PriceObservation
import com.dirzaaulia.loottrack.ui.prices.priceCents
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_cheapshark
import loottrack.shared.generated.resources.detail_close
import loottrack.shared.generated.resources.detail_metric_record_low
import loottrack.shared.generated.resources.detail_metric_tracked_by
import loottrack.shared.generated.resources.detail_metric_trend
import loottrack.shared.generated.resources.detail_not_available
import loottrack.shared.generated.resources.detail_steamdb_sync
import loottrack.shared.generated.resources.detail_tracker_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DetailTopHeader(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val headerPad = modifier.fillMaxWidth().padding(
        top = DetailTokens.heroFloatingTopPadding,
        bottom = DetailTokens.headerBottomPadding,
        start = DetailTokens.contentHorizontalPadding,
        end = DetailTokens.contentHorizontalPadding,
    )
    Column(
        modifier = headerPad,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .padding(bottom = DetailTokens.dragHandleBottomMargin)
                .size(DetailTokens.dragHandleWidth, DetailTokens.dragHandleHeight)
                .clip(CircleShape)
                .background(StitchColors.Slate200.copy(alpha = DetailTokens.ALPHA_HANDLE)),
        )
        DetailTopBarRow(onClose = onClose)
    }
}

@Composable
private fun DetailTopBarRow(onClose: () -> Unit) {
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = DetailTokens.fontBadge,
        letterSpacing = DetailTokens.trackingWider,
    )
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Surface(
            color = StitchColors.Midnight.copy(alpha = DetailTokens.ALPHA_CARD_RETAIL),
            shape = CircleShape,
            border = BorderStroke(DetailTokens.borderThin, StitchColors.PurpleBorderStrong),
        ) {
            Row(
                modifier = Modifier.padding(DetailTokens.pillHorizontalPadding, DetailTokens.closeVerticalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DetailTokens.headerSpacing),
            ) {
                Box(Modifier.size(DetailTokens.statusDotSize).clip(CircleShape).background(StitchColors.NeonEmerald))
                Text(
                    stringResource(Res.string.detail_tracker_label),
                    style = labelStyle,
                    fontWeight = FontWeight.SemiBold,
                    color = StitchColors.Slate100,
                )
            }
        }
        Surface(
            onClick = onClose,
            shape = CircleShape,
            color = StitchColors.Midnight.copy(alpha = DetailTokens.ALPHA_DARK_CHIP),
            border = BorderStroke(DetailTokens.borderThin, StitchColors.PurpleBorderStrong),
        ) {
            val pad = Modifier.padding(DetailTokens.closeHorizontalPadding, DetailTokens.closeVerticalPadding)
            val style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontBody)
            Text(stringResource(Res.string.detail_close), style = style, color = StitchColors.Pink400, modifier = pad)
        }
    }
}

@Composable
internal fun DetailMetricsGrid(
    lowestPrice: String?,
    currentPrice: String,
    formatPrice: (String) -> String,
    history: List<PriceObservation> = emptyList(),
) {
    val lowCents = lowestPrice?.let(::priceCents)
    val currCents = priceCents(currentPrice)
    val isAtLow = lowCents != null && currCents != null && currCents <= lowCents
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(DetailTokens.metricGridSpacing)) {
        MetricCard(
            title = stringResource(Res.string.detail_metric_record_low),
            value = lowestPrice?.let(formatPrice) ?: stringResource(Res.string.detail_not_available),
            subtitle = recordLowSubtitle(isAtLow, lowCents, currCents, formatPrice),
            subtitleColor = if (isAtLow) StitchColors.NeonEmerald else StitchColors.TextMuted,
            modifier = Modifier.weight(1f),
        )
        MetricCard(
            title = stringResource(Res.string.detail_metric_trend),
            value = trendValueLabel(history, formatPrice),
            subtitle = trendTimeLabel(history),
            subtitleColor = StitchColors.TextPurpleSub,
            modifier = Modifier.weight(1f),
        )
        MetricCard(
            title = stringResource(Res.string.detail_metric_tracked_by),
            value = stringResource(Res.string.detail_cheapshark),
            subtitle = stringResource(Res.string.detail_steamdb_sync),
            subtitleColor = StitchColors.TextPurpleSub,
            modifier = Modifier.weight(1f),
        )
    }
}
