package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import com.dirzaaulia.loottrack.theme.NeonPinkPrimary
import com.dirzaaulia.loottrack.ui.components.SteamDeckBadge
import com.dirzaaulia.loottrack.ui.prices.priceComparison
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.deal_alert_set
import loottrack.shared.generated.resources.deal_discount
import loottrack.shared.generated.resources.price_free
import loottrack.shared.generated.resources.price_was
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DealArtwork(
    deal: CheapSharkDeal,
    isAlertSet: Boolean,
    modifier: Modifier = Modifier,
    compactDeckBadge: Boolean = false,
) {
    Box(modifier.fillMaxWidth()) {
        AsyncImage(deal.thumb, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        val gradient = Brush.verticalGradient(listOf(Color.Transparent, DealCardTokens.cardSurface))
        Box(Modifier.fillMaxSize().background(gradient))
        DealArtworkBadges(deal, isAlertSet, Modifier.align(Alignment.TopStart).padding(DealCardTokens.compactSpacing))
        deal.deckStatus?.let { status ->
            val badgeModifier = Modifier.align(Alignment.BottomStart).padding(DealCardTokens.compactSpacing)
            SteamDeckBadge(status = status, modifier = badgeModifier, compact = compactDeckBadge)
        }
    }
}

@Composable
private fun DealArtworkBadges(deal: CheapSharkDeal, isAlertSet: Boolean, modifier: Modifier = Modifier) {
    val comparison = priceComparison(deal.salePrice, deal.normalPrice)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(DealCardTokens.badgeSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (comparison?.current == 0L) {
            DealBadge(stringResource(Res.string.price_free), NeonPinkPrimary, Color.White)
        } else if (comparison != null && comparison.discount > 0) {
            DealBadge(stringResource(Res.string.deal_discount, comparison.discount), NeonPinkPrimary, Color.White)
        }
        if (isAlertSet) {
            DealBadge(stringResource(Res.string.deal_alert_set), DealCardTokens.emeraldBadgeBg, EmeraldAccent)
        }
    }
}

@Composable
private fun DealBadge(text: String, bg: Color, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(DealCardTokens.badgeCorner), color = bg) {
        val pad = Modifier.padding(horizontal = DealCardTokens.badgeHorizontal, vertical = DealCardTokens.badgeVertical)
        Text(text, pad, color = color, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
internal fun DealCardTitle(title: String, modifier: Modifier = Modifier, maxLines: Int = 1) {
    Text(
        text = title,
        modifier = modifier,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun DealPrices(
    sale: String,
    regular: String,
    modifier: Modifier = Modifier,
    showRegular: Boolean = true,
    compact: Boolean = false,
) {
    val saleStyle = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.headlineSmall
    if (compact) {
        Column(modifier) {
            Text(sale, style = saleStyle, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            if (showRegular) RegularPriceText(regular, compact = true)
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(DealCardTokens.compactSpacing),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(sale, style = saleStyle, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            if (showRegular) RegularPriceText(stringResource(Res.string.price_was, regular), compact = false)
        }
    }
}

@Composable
private fun RegularPriceText(text: String, compact: Boolean) {
    val style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall
    Text(
        text = text,
        style = style,
        textDecoration = TextDecoration.LineThrough,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
