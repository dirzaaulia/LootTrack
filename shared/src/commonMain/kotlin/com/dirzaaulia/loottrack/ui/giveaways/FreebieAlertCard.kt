package com.dirzaaulia.loottrack.ui.giveaways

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.giveaways_push_card_badge
import loottrack.shared.generated.resources.giveaways_push_card_desc
import loottrack.shared.generated.resources.giveaways_push_card_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FreebieAlertToggleCard(
    isPushEnabled: Boolean,
    isPushSupported: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isPushSupported) return
    Surface(
        shape = RoundedCornerShape(GiveawaysTokens.cardCorner),
        color = GiveawaysTokens.obsidian800,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(GiveawaysTokens.contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FreebieAlertTexts(modifier = Modifier.weight(1f).padding(end = GiveawaysTokens.itemSpacing))
            Switch(
                checked = isPushEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = EmeraldAccent,
                    uncheckedThumbColor = GiveawaysTokens.obsidian600,
                    uncheckedTrackColor = GiveawaysTokens.obsidian850,
                ),
            )
        }
    }
}

@Composable
private fun FreebieAlertTexts(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.tightSpacing),
    ) {
        FreebieAlertBadgeRow()
        Text(
            text = stringResource(Res.string.giveaways_push_card_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            text = stringResource(Res.string.giveaways_push_card_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FreebieAlertBadgeRow() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.tightSpacing),
    ) {
        Box(Modifier.size(GiveawaysTokens.smallDotSize).background(EmeraldAccent, CircleShape))
        Surface(
            shape = CircleShape,
            color = GiveawaysTokens.emeraldBadgeBg,
            border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.emeraldBadgeBorder),
        ) {
            val pad = Modifier.padding(
                horizontal = GiveawaysTokens.badgeHorizontal,
                vertical = GiveawaysTokens.badgeVertical,
            )
            Text(
                text = stringResource(Res.string.giveaways_push_card_badge),
                color = EmeraldAccent,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.labelSmall,
                modifier = pad,
            )
        }
    }
}
