package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_badge_lowest
import loottrack.shared.generated.resources.detail_cheaper_than_steam
import loottrack.shared.generated.resources.detail_discount_badge
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StoreDiscountBadge(isLowest: Boolean, discount: Int) {
    val pad = Modifier.padding(horizontal = DetailTokens.compactSpacing, vertical = DetailTokens.borderThin)
    if (isLowest) {
        Surface(color = StitchColors.NeonPink, shape = RoundedCornerShape(DetailTokens.badgeCornerRadius)) {
            val style = MaterialTheme.typography.labelSmall.copy(
                fontSize = DetailTokens.fontMicro,
                letterSpacing = DetailTokens.trackingWide,
            )
            Text(
                stringResource(Res.string.detail_badge_lowest),
                style = style,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = pad,
            )
        }
    } else if (discount > 0) {
        val borderColor = StitchColors.Pink800.copy(alpha = DetailTokens.ALPHA_BADGE_BORDER)
        Surface(
            color = StitchColors.Pink950.copy(alpha = DetailTokens.ALPHA_CARD_RETAIL),
            shape = RoundedCornerShape(DetailTokens.badgeCornerRadius),
            border = BorderStroke(DetailTokens.borderThin, borderColor),
        ) {
            Text(
                stringResource(Res.string.detail_discount_badge, discount),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontTiny),
                fontWeight = FontWeight.Medium,
                color = StitchColors.Pink400,
                modifier = pad,
            )
        }
    }
}

@Composable
internal fun ArbitrageBadge(savingsVsSteam: String) {
    val pad = Modifier.padding(horizontal = DetailTokens.compactSpacing, vertical = DetailTokens.borderThin)
    val borderColor = StitchColors.NeonEmerald.copy(alpha = DetailTokens.ALPHA_BADGE_BORDER)
    Surface(
        color = StitchColors.NeonEmerald.copy(alpha = DetailTokens.ALPHA_BADGE_BG),
        shape = RoundedCornerShape(DetailTokens.badgeCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, borderColor),
    ) {
        Text(
            stringResource(Res.string.detail_cheaper_than_steam, savingsVsSteam),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontTiny),
            fontWeight = FontWeight.Bold,
            color = StitchColors.NeonEmerald,
            modifier = pad,
        )
    }
}
