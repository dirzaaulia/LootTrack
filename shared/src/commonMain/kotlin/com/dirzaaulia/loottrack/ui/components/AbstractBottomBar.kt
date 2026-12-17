package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.dirzaaulia.loottrack.ui.deals.GIVEAWAYS_TAB_INDEX
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.nav_deals
import loottrack.shared.generated.resources.nav_freebies
import loottrack.shared.generated.resources.nav_info
import loottrack.shared.generated.resources.nav_saved
import org.jetbrains.compose.resources.stringResource

@Composable
fun AbstractFloatingBottomBar(selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(NavigationTokens.dockCorner),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(NavigationTokens.border, MaterialTheme.colorScheme.outline),
    ) {
        LootTrackNavigationTabs(
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = Modifier.padding(NavigationTokens.inset),
        )
    }
}

@Composable
internal fun LootTrackNavigationTabs(selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val labels = listOf(
        0 to stringResource(Res.string.nav_deals),
        GIVEAWAYS_TAB_INDEX to stringResource(Res.string.nav_freebies),
        1 to stringResource(Res.string.nav_saved),
        2 to stringResource(Res.string.nav_info),
    )
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(NavigationTokens.tabSpacing)) {
        labels.forEach { (index, label) ->
            NavigationTabItem(label = label, selected = selectedIndex == index, onClick = { onSelect(index) })
        }
    }
}

@Composable
private fun RowScope.NavigationTabItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val background = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = NavigationTokens.ACTIVE_BG_ALPHA)
    } else {
        Color.Transparent
    }
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(NavigationTokens.tabCorner))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = NavigationTokens.tabVerticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(NavigationTokens.tabSpacing),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .width(NavigationTokens.indicatorWidth)
                    .height(NavigationTokens.indicatorHeight)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
    }
}
