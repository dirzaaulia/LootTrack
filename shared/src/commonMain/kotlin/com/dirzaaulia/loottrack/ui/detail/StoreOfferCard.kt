package com.dirzaaulia.loottrack.ui.detail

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.dirzaaulia.loottrack.model.CheapSharkStore
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.ui.prices.PriceComparison
import com.dirzaaulia.loottrack.ui.prices.asPrice
import com.dirzaaulia.loottrack.ui.prices.priceComparison
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_badge_lowest
import loottrack.shared.generated.resources.detail_discount_badge
import loottrack.shared.generated.resources.detail_official_key
import loottrack.shared.generated.resources.detail_regular_retail
import loottrack.shared.generated.resources.detail_save_amount
import loottrack.shared.generated.resources.detail_save_bullet
import loottrack.shared.generated.resources.detail_store_fallback
import loottrack.shared.generated.resources.detail_was_prefix
import loottrack.shared.generated.resources.price_free
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StoreOfferCard(
    offer: GameDealInfo,
    stores: List<CheapSharkStore>,
    formatPrice: (String) -> String,
    isSelected: Boolean,
    isLowest: Boolean,
    onClick: () -> Unit,
    savingsVsSteam: String? = null,
) {
    val storeName = stores.firstOrNull { it.storeId == offer.storeId }?.storeName
        ?: stringResource(Res.string.detail_store_fallback, offer.storeId)
    val comp = priceComparison(offer.price, offer.retailPrice)
    val isDiscounted = comp != null && comp.saved > 0
    val isFeatured = isSelected || isLowest || isDiscounted
    Surface(
        onClick = onClick,
        color = StitchColors.SurfaceCard.copy(alpha = storeCardAlpha(isSelected, isLowest, isDiscounted)),
        shape = RoundedCornerShape(DetailTokens.storeCardCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, storeBorderColor(isSelected, isLowest, isDiscounted)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.storeRowPadding(isFeatured), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            StoreOfferLeft(
                storeName = storeName,
                retailPrice = offer.retailPrice,
                comp = comp,
                isLowest = isLowest,
                isSelected = isSelected,
                savingsVsSteam = savingsVsSteam,
                formatPrice = formatPrice,
                modifier = Modifier.weight(1f),
            )
            StoreOfferRight(offer.price, comp, isLowest, isSelected, formatPrice)
        }
    }
}

@Composable
private fun StoreOfferLeft(
    storeName: String,
    retailPrice: String,
    comp: PriceComparison?,
    isLowest: Boolean,
    isSelected: Boolean,
    savingsVsSteam: String?,
    formatPrice: (String) -> String,
    modifier: Modifier = Modifier,
) {
    val isDiscounted = comp != null && comp.saved > 0
    val isFeatured = isDiscounted || isLowest || isSelected
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(DetailTokens.metricTextSpacing)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DetailTokens.storeSectionSpacing),
        ) {
            val fontSize = if (isFeatured) DetailTokens.fontBody else DetailTokens.fontSmall
            Text(
                text = storeName,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = fontSize),
                fontWeight = if (isFeatured) FontWeight.Bold else FontWeight.SemiBold,
                color = when {
                    isSelected || isLowest -> Color.White
                    isDiscounted -> StitchColors.Slate200
                    else -> StitchColors.Slate300
                },
            )
            StoreDiscountBadge(isLowest = isLowest, discount = comp?.discount ?: 0)
            if (savingsVsSteam != null) {
                ArbitrageBadge(savingsVsSteam = savingsVsSteam)
            }
        }
        StoreOfferSubtitle(storeName = storeName, retailPrice = retailPrice, comp = comp, formatPrice = formatPrice)
    }
}

@Composable
private fun StoreOfferSubtitle(
    storeName: String,
    retailPrice: String,
    comp: PriceComparison?,
    formatPrice: (String) -> String,
) {
    if (comp != null && comp.saved > 0) {
        val saveLabel = if (comp.discount >= FULL_DISCOUNT_PERCENT) {
            "${comp.discount}%"
        } else {
            formatPrice(comp.saved.asPrice())
        }
        val wasPrefix = stringResource(Res.string.detail_was_prefix)
        val saveBullet = stringResource(Res.string.detail_save_bullet, saveLabel)
        Text(
            text = buildAnnotatedString {
                append(wasPrefix)
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) { append(formatPrice(retailPrice)) }
                append(saveBullet)
            },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = DetailTokens.fontBadge),
            color = StitchColors.TextMuted,
        )
    } else {
        Text(
            text = storeEditionLabel(storeName),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = DetailTokens.fontTiny),
            color = StitchColors.TextMuted,
        )
    }
}

@Composable
private fun StoreOfferRight(
    price: String,
    comp: PriceComparison?,
    isLowest: Boolean,
    isSelected: Boolean,
    formatPrice: (String) -> String,
) {
    val isFree = price.isZeroPrice()
    val isDiscounted = comp != null && comp.saved > 0
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DetailTokens.storeRightSpacing),
    ) {
        Column(horizontalAlignment = Alignment.End) {
            val fontSize = if (isLowest || isFree) DetailTokens.fontStoreFeaturedPrice else DetailTokens.fontBody
            val priceColor = if (isLowest || isDiscounted || isFree) {
                StitchColors.NeonPink
            } else {
                StitchColors.Pink400.copy(alpha = DetailTokens.ALPHA_CARD_METRIC)
            }
            Text(
                text = if (isFree) stringResource(Res.string.price_free) else formatPrice(price),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = fontSize),
                fontWeight = when {
                    isFree -> FontWeight.Black
                    isLowest || isDiscounted -> FontWeight.Bold
                    else -> FontWeight.SemiBold
                },
                color = priceColor,
            )
            StorePriceSubLabel(comp = comp, isLowest = isLowest, isDiscounted = isDiscounted, formatPrice = formatPrice)
        }
        if (isSelected) {
            val checkMod = Modifier.size(DetailTokens.storeCheckSize).clip(CircleShape)
                .background(StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_BADGE_BG))
            Box(modifier = checkMod, contentAlignment = Alignment.Center) {
                CheckmarkIcon(tint = StitchColors.NeonPink, modifier = Modifier.size(DetailTokens.deckIconSize))
            }
        }
    }
}

@Composable
private fun StorePriceSubLabel(
    comp: PriceComparison?,
    isLowest: Boolean,
    isDiscounted: Boolean,
    formatPrice: (String) -> String,
) {
    if (isLowest && comp != null && comp.saved > 0) {
        Text(
            text = stringResource(Res.string.detail_save_amount, formatPrice(comp.saved.asPrice())),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontMicro),
            color = StitchColors.NeonEmerald,
            fontWeight = FontWeight.Medium,
        )
    } else {
        val labelRes = if (isDiscounted) Res.string.detail_official_key else Res.string.detail_regular_retail
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontTiny),
            color = StitchColors.TextMuted,
        )
    }
}

private const val FULL_DISCOUNT_PERCENT = 100
