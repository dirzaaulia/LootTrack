package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.prices.priceComparison
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.deal_rating_subtitle
import loottrack.shared.generated.resources.deal_top_discounts
import org.jetbrains.compose.resources.stringResource

@Composable
fun FlashDealsCarousel(
    deals: List<CheapSharkDeal>,
    formatPrice: (String) -> String,
    onDealClick: (CheapSharkDeal) -> Unit,
    modifier: Modifier = Modifier,
    isAlertSet: (CheapSharkDeal) -> Boolean = { false },
) {
    val topDeals = remember(deals) {
        deals.distinctBy { it.dealId }.sortedByDescending { it.savingsPercent() }.take(DealCardTokens.MAX_FLASH_DEALS)
    }
    if (topDeals.isEmpty()) return
    val showAds = !isAdsDisabledGlobal
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DealCardTokens.spacing)) {
        FlashDealsHeader()
        LazyRow(
            contentPadding = PaddingValues(horizontal = DealCardTokens.tightSpacing),
            horizontalArrangement = Arrangement.spacedBy(DealCardTokens.spacing),
        ) {
            flashCards(topDeals, formatPrice, isAlertSet, onDealClick, showAds)
        }
    }
}

@Composable
private fun FlashDealsHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DealCardTokens.compactSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(DealCardTokens.sectionAccentWidth)
                .height(DealCardTokens.sectionAccentHeight)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
        Text(
            text = stringResource(Res.string.deal_top_discounts),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun LazyListScope.flashCards(
    deals: List<CheapSharkDeal>,
    formatPrice: (String) -> String,
    isAlertSet: (CheapSharkDeal) -> Boolean,
    onClick: (CheapSharkDeal) -> Unit,
    showAds: Boolean,
) {
    deals.forEachIndexed { index, deal ->
        item(key = "flash_${deal.dealId}") {
            FlashDealCard(deal, formatPrice(deal.salePrice), formatPrice(deal.normalPrice), isAlertSet(deal)) {
                onClick(deal)
            }
        }
        if (showAds && (index + 1) % DealCardTokens.FLASH_AD_INTERVAL == 0 && index < deals.lastIndex) {
            item(key = "flash_ad_$index") { FlashDealAdCard() }
        }
    }
}

@Composable
private fun FlashDealCard(
    deal: CheapSharkDeal,
    sale: String,
    regular: String,
    isAlertSet: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DealCardTokens.cardCorner),
        color = DealCardTokens.cardSurface,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.cardBorder),
        modifier = Modifier.width(DealCardTokens.flashWidth),
    ) {
        Column {
            DealArtwork(deal, isAlertSet, Modifier.height(DealCardTokens.gridCoverHeight), compactDeckBadge = true)
            Column(
                modifier = Modifier.padding(DealCardTokens.cardPadding),
                verticalArrangement = Arrangement.spacedBy(DealCardTokens.tightSpacing),
            ) {
                DealCardTitle(deal.title)
                Text(
                    text = stringResource(Res.string.deal_rating_subtitle, deal.dealRating),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                HorizontalDivider(color = DealCardTokens.cardBorder.copy(alpha = DealCardTokens.DIVIDER_ALPHA))
                FlashDealFooter(deal = deal, sale = sale, regular = regular)
            }
        }
    }
}

@Composable
private fun FlashDealFooter(deal: CheapSharkDeal, sale: String, regular: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DealPrices(
            sale,
            regular,
            showRegular = priceComparison(deal.salePrice, deal.normalPrice)?.regular != null,
            compact = true,
        )
        Surface(
            shape = RoundedCornerShape(DealCardTokens.badgeCorner),
            color = DealCardTokens.catalogSurface,
            border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.cardBorder),
            modifier = Modifier.size(DealCardTokens.flashPlusButtonSize),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun FlashDealAdCard(modifier: Modifier = Modifier) {
    FlashAdContent(modifier)
}
