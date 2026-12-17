package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.watchlist_steam_connect
import loottrack.shared.generated.resources.watchlist_steam_sync_badge
import loottrack.shared.generated.resources.watchlist_steam_sync_desc
import loottrack.shared.generated.resources.watchlist_steam_sync_time
import loottrack.shared.generated.resources.watchlist_steam_sync_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SteamWishlistSuggestionCard(onConnectSteam: () -> Unit, modifier: Modifier = Modifier) {
    val grad = Brush.horizontalGradient(
        listOf(SavedTokens.steamGradStart, SavedTokens.steamGradMid, SavedTokens.steamGradEnd),
    )
    Surface(
        shape = RoundedCornerShape(SavedTokens.cardCorner),
        color = Color.Transparent,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.cyanBadgeBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.background(grad).padding(SavedTokens.padding),
            verticalArrangement = Arrangement.spacedBy(SavedTokens.compactSpacing),
        ) {
            SteamSuggestionHeader()
            HorizontalDivider(color = SavedTokens.obsidian700)
            SteamSuggestionFooter(onConnectSteam = onConnectSteam)
        }
    }
}

@Composable
private fun SteamSuggestionHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(end = SavedTokens.compactSpacing),
            verticalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing),
        ) {
            Text(
                text = stringResource(Res.string.watchlist_steam_sync_badge),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = SavedTokens.cyan,
            )
            Text(
                text = stringResource(Res.string.watchlist_steam_sync_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                text = stringResource(Res.string.watchlist_steam_sync_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SteamSuggestionIcon()
    }
}

@Composable
private fun SteamSuggestionFooter(onConnectSteam: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.watchlist_steam_sync_time),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            onClick = onConnectSteam,
            shape = RoundedCornerShape(SavedTokens.innerCorner),
            color = SavedTokens.cyanBadgeBg,
            border = BorderStroke(SavedTokens.borderWidth, SavedTokens.cyanBadgeBorder),
            modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
            Text(
                text = "${stringResource(Res.string.watchlist_steam_connect)} ↗",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = SavedTokens.cyan,
            )
        }
    }
}

@Composable
private fun SteamSuggestionIcon() {
    Surface(
        shape = RoundedCornerShape(SavedTokens.innerCorner),
        color = SavedTokens.cyanBadgeBg,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.cyanBadgeBorder),
        modifier = Modifier.size(SavedTokens.steamIconSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "♨",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = SavedTokens.cyan,
            )
        }
    }
}
