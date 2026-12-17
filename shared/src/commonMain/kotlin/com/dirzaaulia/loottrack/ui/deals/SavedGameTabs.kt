package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dirzaaulia.loottrack.ui.deals.components.SavedTokens
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.saved_tab_notifications
import loottrack.shared.generated.resources.wishlist_alerts_tab
import loottrack.shared.generated.resources.wishlist_tab
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavedGameTabs(selected: Int, alertsCount: Int = 0, onSelect: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = SavedTokens.padding)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SavedTabItem(
                label = stringResource(Res.string.wishlist_alerts_tab),
                isSelected = selected == 0,
                badgeText = if (alertsCount > 0) alertsCount.toString() else null,
                onClick = { onSelect(0) },
                modifier = Modifier.weight(1f),
            )
            SavedTabItem(
                label = stringResource(Res.string.wishlist_tab),
                isSelected = selected == 1,
                hasCyanDot = true,
                onClick = { onSelect(1) },
                modifier = Modifier.weight(1f),
            )
            SavedTabItem(
                label = stringResource(Res.string.saved_tab_notifications),
                isSelected = selected == 2,
                badgeText = "0",
                onClick = { onSelect(2) },
                modifier = Modifier.weight(1f),
            )
        }
        HorizontalDivider(color = SavedTokens.obsidian700)
    }
}

@Composable
private fun SavedTabItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    hasCyanDot: Boolean = false,
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = SavedTokens.compactSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SavedTabContent(label = label, isSelected = isSelected, badgeText = badgeText, hasCyanDot = hasCyanDot)
        SavedTabIndicator(isSelected = isSelected)
    }
}

@Composable
private fun SavedTabContent(label: String, isSelected: Boolean, badgeText: String?, hasCyanDot: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SavedTokens.compactSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (badgeText != null) {
            SavedTabBadge(badgeText = badgeText, isSelected = isSelected)
        } else if (hasCyanDot) {
            Box(Modifier.size(SavedTokens.dotSize).background(SavedTokens.cyan, CircleShape))
        }
    }
}

@Composable
private fun SavedTabBadge(badgeText: String, isSelected: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (isSelected) SavedTokens.neonPinkBg else SavedTokens.obsidian700,
        border = BorderStroke(
            SavedTokens.borderWidth,
            if (isSelected) SavedTokens.neonPinkBorder else Color.Transparent,
        ),
    ) {
        Text(
            text = badgeText,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) SavedTokens.neonPinkLight else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SavedTabIndicator(isSelected: Boolean) {
    val barColor = if (isSelected) SavedTokens.neonPink else Color.Transparent
    Box(
        modifier = Modifier
            .padding(top = SavedTokens.compactSpacing)
            .width(36.dp)
            .height(SavedTokens.underlineHeight)
            .background(barColor, RoundedCornerShape(SavedTokens.badgeCorner)),
    )
}
