package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dirzaaulia.loottrack.model.SavedAlert
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.watchlist_away
import loottrack.shared.generated.resources.watchlist_current
import loottrack.shared.generated.resources.watchlist_progress
import loottrack.shared.generated.resources.watchlist_target_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AlertPriceTargets(alert: SavedAlert, formatPrice: (String) -> String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SavedTokens.compactSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(SavedTokens.badgeCorner),
            color = SavedTokens.neonPinkBg,
            border = BorderStroke(SavedTokens.borderWidth, SavedTokens.neonPinkBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.watchlist_target_label),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = SavedTokens.neonPinkLight,
                )
                Text(
                    text = formatPrice(alert.targetPriceUsd),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
            }
        }
        val initial = alert.initialSalePriceUsd.toDoubleOrNull()
        if (initial != null && initial > 0.0) {
            Text(
                text = stringResource(Res.string.watchlist_current, formatPrice(alert.initialSalePriceUsd)),
                style = MaterialTheme.typography.labelSmall,
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun AlertProgressBar(alert: SavedAlert, formatPrice: (String) -> String) {
    val target = alert.targetPriceUsd.toDoubleOrNull() ?: 0.0
    val initial = alert.initialSalePriceUsd.toDoubleOrNull() ?: (target * SavedTokens.TARGET_PREVIEW_RATIO)
    val diff = (initial - target).coerceAtLeast(0.0)
    val fraction = if (initial > 0) {
        (target / initial).toFloat().coerceIn(SavedTokens.MIN_PROGRESS, SavedTokens.MAX_PROGRESS)
    } else {
        SavedTokens.DEFAULT_PROGRESS
    }
    val grad = Brush.horizontalGradient(listOf(SavedTokens.violetGradientStart, SavedTokens.neonPink))

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        AlertProgressHeader(away = formatPrice(diff.toString()))
        AlertProgressTrack(fraction = fraction, gradient = grad)
    }
}

@Composable
private fun AlertProgressHeader(away: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.watchlist_progress),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.watchlist_away, away),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = SavedTokens.neonPinkLight,
        )
    }
}

@Composable
private fun AlertProgressTrack(fraction: Float, gradient: Brush) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(SavedTokens.progressHeight)
            .clip(RoundedCornerShape(SavedTokens.badgeCorner))
            .background(SavedTokens.obsidian700),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(SavedTokens.progressHeight)
                .clip(RoundedCornerShape(SavedTokens.badgeCorner))
                .background(gradient),
        )
    }
}

@Composable
internal fun AlertEmailRow(email: String) {
    Surface(
        shape = RoundedCornerShape(SavedTokens.badgeCorner),
        color = SavedTokens.obsidian900.copy(alpha = SavedTokens.EMAIL_BG_ALPHA),
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.obsidian700),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("✉", style = MaterialTheme.typography.labelSmall, color = SavedTokens.neonPink)
            Text(
                text = email,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
