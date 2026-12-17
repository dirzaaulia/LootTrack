package com.dirzaaulia.loottrack.ui.giveaways

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.giveaways_active_now
import loottrack.shared.generated.resources.giveaways_attribution
import loottrack.shared.generated.resources.giveaways_ends
import loottrack.shared.generated.resources.giveaways_expiration_label
import loottrack.shared.generated.resources.giveaways_filter_all
import loottrack.shared.generated.resources.giveaways_filter_dlc
import loottrack.shared.generated.resources.giveaways_filter_epic
import loottrack.shared.generated.resources.giveaways_filter_gog_prime
import loottrack.shared.generated.resources.giveaways_filter_steam
import loottrack.shared.generated.resources.giveaways_free_forever
import loottrack.shared.generated.resources.giveaways_more_live
import loottrack.shared.generated.resources.giveaways_refresh
import loottrack.shared.generated.resources.giveaways_view_all
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GiftBadgeBox() {
    Surface(
        shape = RoundedCornerShape(GiveawaysTokens.innerCorner),
        color = Color.Transparent,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.giftBadgeBorder),
        modifier = Modifier.size(GiveawaysTokens.giftBoxSize),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(listOf(GiveawaysTokens.giftBadgeStart, GiveawaysTokens.giftBadgeEnd)),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "★",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = GiveawaysTokens.neonPinkLight,
            )
        }
    }
}

@Composable
internal fun GiveawaysValueFooter(isLoading: Boolean, onAction: (GiveawaysUiAction) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onAction(GiveawaysUiAction.Attribution) },
            horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(GiveawaysTokens.smallDotSize)
                    .background(MaterialTheme.colorScheme.secondary, CircleShape),
            )
            Text(
                text = stringResource(Res.string.giveaways_attribution),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(Res.string.giveaways_refresh),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = GiveawaysTokens.neonPinkLight,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(enabled = !isLoading) { onAction(GiveawaysUiAction.Refresh) }
                .padding(vertical = GiveawaysTokens.tightSpacing),
        )
    }
}

@Composable
internal fun GiveawayFilterBar(selected: GiveawayPlatformFilter, onSelect: (GiveawayPlatformFilter) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing)) {
        items(GiveawayPlatformFilter.entries, key = { it.name }) { filter ->
            val isSelected = filter == selected
            Surface(
                onClick = { onSelect(filter) },
                shape = CircleShape,
                color = if (isSelected) GiveawaysTokens.neonPink else GiveawaysTokens.obsidian800,
                border = BorderStroke(
                    GiveawaysTokens.borderWidth,
                    if (isSelected) GiveawaysTokens.neonPink else GiveawaysTokens.obsidian700,
                ),
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(
                    text = giveawayFilterLabel(filter),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        horizontal = GiveawaysTokens.pillHorizontal,
                        vertical = GiveawaysTokens.pillVertical,
                    ),
                )
            }
        }
    }
}

@Composable
private fun giveawayFilterLabel(filter: GiveawayPlatformFilter): String = stringResource(
    when (filter) {
        GiveawayPlatformFilter.ALL -> Res.string.giveaways_filter_all
        GiveawayPlatformFilter.EPIC -> Res.string.giveaways_filter_epic
        GiveawayPlatformFilter.STEAM -> Res.string.giveaways_filter_steam
        GiveawayPlatformFilter.GOG_PRIME -> Res.string.giveaways_filter_gog_prime
        GiveawayPlatformFilter.DLC_LOOT -> Res.string.giveaways_filter_dlc
    },
)

@Composable
internal fun GiveawaysFeedHeader(count: Int, onViewAll: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.giveaways_more_live),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.giveaways_view_all, count),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = GiveawaysTokens.neonPink,
            modifier = Modifier
                .clip(RoundedCornerShape(GiveawaysTokens.badgeCorner))
                .clickable(onClick = onViewAll)
                .padding(
                    horizontal = GiveawaysTokens.smallBadgeHorizontal,
                    vertical = GiveawaysTokens.smallBadgeVertical,
                ),
        )
    }
}

@Composable
internal fun GiveawayExpirationBar(endsAt: String?) {
    Surface(
        shape = RoundedCornerShape(GiveawaysTokens.innerCorner),
        color = GiveawaysTokens.obsidian800,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(GiveawaysTokens.compactPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExpirationDetails(endsAt = endsAt)
            Surface(
                shape = RoundedCornerShape(GiveawaysTokens.badgeCorner),
                color = GiveawaysTokens.roseBadgeBg,
                border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.roseBadgeBorder),
            ) {
                val pad = Modifier.padding(
                    horizontal = GiveawaysTokens.smallBadgeHorizontal,
                    vertical = GiveawaysTokens.smallBadgeVertical,
                )
                Text(
                    text = stringResource(Res.string.giveaways_active_now),
                    modifier = pad,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GiveawaysTokens.neonPinkLight,
                )
            }
        }
    }
}

@Composable
private fun ExpirationDetails(endsAt: String?) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val boxMod = Modifier
            .size(GiveawaysTokens.clockBoxSize)
            .clip(RoundedCornerShape(GiveawaysTokens.badgeCorner))
            .background(GiveawaysTokens.clockBadgeBg)
        Box(boxMod, contentAlignment = Alignment.Center) {
            Text("⏱", style = MaterialTheme.typography.labelSmall, color = GiveawaysTokens.neonPink)
        }
        Column {
            Text(
                text = stringResource(Res.string.giveaways_expiration_label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val endText = endsAt?.let { stringResource(Res.string.giveaways_ends, it) }
                ?: stringResource(Res.string.giveaways_free_forever)
            Text(
                text = endText,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
