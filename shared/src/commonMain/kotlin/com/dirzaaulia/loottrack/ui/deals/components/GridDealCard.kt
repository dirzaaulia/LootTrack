package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import com.dirzaaulia.loottrack.ui.prices.priceComparison
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.deal_alert_set
import loottrack.shared.generated.resources.deal_discount_short
import loottrack.shared.generated.resources.deal_rating_subtitle
import loottrack.shared.generated.resources.deal_view_prices
import loottrack.shared.generated.resources.price_free
import loottrack.shared.generated.resources.steam_owned_badge
import org.jetbrains.compose.resources.stringResource

@Composable
fun GridDealCard(
    deal: CheapSharkDeal,
    formattedSalePrice: String,
    formattedNormalPrice: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAlertSet: Boolean = false,
) {
    val comparison = priceComparison(deal.salePrice, deal.normalPrice)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DealCardTokens.cardCorner),
        color = DealCardTokens.catalogSurface,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.cardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(DealCardTokens.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(DealCardTokens.spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = deal.thumb,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(DealCardTokens.catalogThumbSize)
                    .clip(RoundedCornerShape(DealCardTokens.catalogThumbCorner)),
            )
            GridDealSummary(
                deal = deal,
                isAlertSet = isAlertSet,
                discount = comparison?.discount ?: 0,
                isFree = comparison?.current == 0L,
                modifier = Modifier.weight(1f),
            )
            GridDealPriceColumn(
                sale = formattedSalePrice,
                regular = formattedNormalPrice,
                showRegular = comparison?.regular != null,
                isFree = comparison?.current == 0L,
            )
        }
    }
}

@Composable
private fun GridDealSummary(
    deal: CheapSharkDeal,
    isAlertSet: Boolean,
    discount: Int,
    isFree: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealCardTokens.tightSpacing)) {
        Text(
            text = deal.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(DealCardTokens.badgeSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DealDiscountPill(discount = discount, isFree = isFree)
            val ratingLabel = stringResource(Res.string.deal_rating_subtitle, deal.dealRating)
            val viewPricesLabel = stringResource(Res.string.deal_view_prices)
            val subtitle = when {
                deal.isOwned -> stringResource(Res.string.steam_owned_badge)
                isAlertSet -> stringResource(Res.string.deal_alert_set)
                else -> "$ratingLabel • $viewPricesLabel"
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GridDealPriceColumn(sale: String, regular: String, showRegular: Boolean, isFree: Boolean) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(DealCardTokens.tightSpacing),
    ) {
        Text(
            text = sale,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (isFree) EmeraldAccent else MaterialTheme.colorScheme.onSurface,
        )
        if (showRegular) {
            Text(
                text = regular,
                style = MaterialTheme.typography.labelSmall,
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DealDiscountPill(discount: Int, isFree: Boolean, modifier: Modifier = Modifier) {
    if (!isFree && discount <= 0) return
    val highDiscount = isFree || discount >= DealCardTokens.HIGH_DISCOUNT_THRESHOLD
    val text = if (isFree) {
        stringResource(Res.string.price_free)
    } else {
        stringResource(Res.string.deal_discount_short, discount)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(DealCardTokens.badgeCorner),
        color = if (highDiscount) DealCardTokens.emeraldBadgeBg else DealCardTokens.indigoBadgeBg,
        border = BorderStroke(
            DealCardTokens.borderWidth,
            if (highDiscount) DealCardTokens.emeraldBadgeBorder else DealCardTokens.indigoBadgeBorder,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (highDiscount) EmeraldAccent else DealCardTokens.indigoBadgeText,
            modifier = Modifier.padding(
                horizontal = DealCardTokens.smallBadgeHorizontal,
                vertical = DealCardTokens.smallBadgeVertical,
            ),
        )
    }
}

@Composable
fun GridDealAdCard(modifier: Modifier = Modifier) {
    CatalogAdContent(modifier)
}
