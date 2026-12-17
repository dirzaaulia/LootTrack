package com.dirzaaulia.loottrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import com.dirzaaulia.loottrack.model.SteamDeckStatus
import com.dirzaaulia.loottrack.theme.AmberAccent
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.deal_deck_playable_short
import loottrack.shared.generated.resources.deal_deck_unsupported_short
import loottrack.shared.generated.resources.deal_deck_verified_short
import loottrack.shared.generated.resources.steam_deck_playable
import loottrack.shared.generated.resources.steam_deck_unknown
import loottrack.shared.generated.resources.steam_deck_unsupported
import loottrack.shared.generated.resources.steam_deck_verified
import org.jetbrains.compose.resources.stringResource

private val DeckBadgeBg = Color(0xE60F172A)
private val DeckBadgeBorder = Color(0xCC334155)
private val DeckBadgeCorner = 6.dp
private val DeckDotSize = 6.dp

@Composable
internal fun SteamDeckBadge(status: SteamDeckStatus, modifier: Modifier = Modifier, compact: Boolean = false) {
    if (status == SteamDeckStatus.Unknown) return
    val accent = when (status) {
        SteamDeckStatus.Verified -> EmeraldAccent
        SteamDeckStatus.Playable -> AmberAccent
        SteamDeckStatus.Unsupported, SteamDeckStatus.Unknown -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(DeckBadgeCorner),
        color = DeckBadgeBg,
        border = BorderStroke(ToolbarTokens.borderWidth, DeckBadgeBorder),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = ToolbarTokens.badgeHorizontal,
                vertical = ToolbarTokens.badgeVertical,
            ),
            horizontalArrangement = Arrangement.spacedBy(ToolbarTokens.compactSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(DeckDotSize).background(accent, CircleShape))
            Text(
                text = steamDeckLabel(status, compact),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (compact) accent else Color.White,
            )
        }
    }
}

@Composable
private fun steamDeckLabel(status: SteamDeckStatus, compact: Boolean): String = stringResource(
    if (compact) {
        when (status) {
            SteamDeckStatus.Verified -> Res.string.deal_deck_verified_short
            SteamDeckStatus.Playable -> Res.string.deal_deck_playable_short
            SteamDeckStatus.Unsupported -> Res.string.deal_deck_unsupported_short
            SteamDeckStatus.Unknown -> Res.string.steam_deck_unknown
        }
    } else {
        when (status) {
            SteamDeckStatus.Verified -> Res.string.steam_deck_verified
            SteamDeckStatus.Playable -> Res.string.steam_deck_playable
            SteamDeckStatus.Unsupported -> Res.string.steam_deck_unsupported
            SteamDeckStatus.Unknown -> Res.string.steam_deck_unknown
        }
    },
)
