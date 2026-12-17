package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.watchlist_active_badge
import loottrack.shared.generated.resources.watchlist_add
import loottrack.shared.generated.resources.watchlist_slots_count
import loottrack.shared.generated.resources.watchlist_slots_desc
import loottrack.shared.generated.resources.watchlist_slots_title
import loottrack.shared.generated.resources.watchlist_slots_upgrade
import loottrack.shared.generated.resources.watchlist_subtitle
import loottrack.shared.generated.resources.watchlist_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavedAlertsHeader(activeCount: Int, onAddAlert: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SavedAlertsTitleRow(activeCount = activeCount)
        AddAlertButton(onAddAlert = onAddAlert)
    }
}

@Composable
private fun SavedAlertsTitleRow(activeCount: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SavedTokens.compactSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.watchlist_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Surface(
                shape = CircleShape,
                color = SavedTokens.emeraldBadgeBg,
                border = BorderStroke(SavedTokens.borderWidth, SavedTokens.emeraldBadgeBorder),
            ) {
                Text(
                    text = stringResource(Res.string.watchlist_active_badge, activeCount),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldAccent,
                )
            }
        }
        Text(
            text = stringResource(Res.string.watchlist_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AddAlertButton(onAddAlert: () -> Unit) {
    Surface(
        onClick = onAddAlert,
        shape = RoundedCornerShape(SavedTokens.innerCorner),
        color = SavedTokens.neonPinkBg,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.neonPinkBorder),
    ) {
        Text(
            text = "+ ${stringResource(Res.string.watchlist_add)}",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = SavedTokens.neonPinkLight,
        )
    }
}

@Composable
internal fun AlertSlotsIndicatorCard(count: Int, onUpgrade: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(SavedTokens.cardCorner),
        color = SavedTokens.obsidian800,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.obsidian700),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(SavedTokens.padding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SavedTokens.spacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SlotBadge(count = count)
                SlotDescription()
            }
            SlotUpgradeButton(onUpgrade = onUpgrade)
        }
    }
}

@Composable
private fun SlotBadge(count: Int) {
    Surface(
        shape = RoundedCornerShape(SavedTokens.badgeCorner),
        color = SavedTokens.obsidian700,
        modifier = Modifier.size(SavedTokens.slotBadgeSize),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.watchlist_slots_count, count),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = SavedTokens.violetGradientStart,
            )
        }
    }
}

@Composable
private fun SlotDescription() {
    Column {
        Text(
            text = stringResource(Res.string.watchlist_slots_title),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            text = stringResource(Res.string.watchlist_slots_desc),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SlotUpgradeButton(onUpgrade: () -> Unit) {
    Surface(
        onClick = onUpgrade,
        shape = RoundedCornerShape(SavedTokens.innerCorner),
        color = Color.Transparent,
    ) {
        Text(
            text = stringResource(Res.string.watchlist_slots_upgrade),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = SavedTokens.neonPinkLight,
        )
    }
}
