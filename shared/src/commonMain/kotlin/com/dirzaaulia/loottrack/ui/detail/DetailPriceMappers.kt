package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.dirzaaulia.loottrack.model.CheapSharkGameDetail
import com.dirzaaulia.loottrack.model.PriceObservation
import com.dirzaaulia.loottrack.ui.prices.asPrice
import com.dirzaaulia.loottrack.ui.prices.priceCents
import kotlin.math.abs
import kotlin.time.Instant
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_above_record_low
import loottrack.shared.generated.resources.detail_at_record_low
import loottrack.shared.generated.resources.detail_direct_activation
import loottrack.shared.generated.resources.detail_drm_free_key
import loottrack.shared.generated.resources.detail_standard_edition
import loottrack.shared.generated.resources.detail_trend_unchanged
import loottrack.shared.generated.resources.price_free
import org.jetbrains.compose.resources.stringResource

internal fun CheapSharkGameDetail.validatedOffers() = copy(
    deals = deals.filter {
        it.dealId.isNotBlank() && it.storeId.isNotBlank() &&
            it.price.validPrice() != null && it.retailPrice.validPrice() != null
    }.distinctBy { it.dealId }.sortedBy { it.price.toDouble() },
)

internal fun String.validPrice() = toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }

internal fun String.isZeroPrice(): Boolean = this == "0" || this == "0.0" || this == "0.00"

@Composable
internal fun heroMainPrice(currentPrice: String, formatPrice: (String) -> String): String =
    if (currentPrice.isZeroPrice()) stringResource(Res.string.price_free) else formatPrice(currentPrice)

@Composable
internal fun storeEditionLabel(storeName: String): String = when {
    storeName.contains("GamersGate", ignoreCase = true) -> stringResource(Res.string.detail_direct_activation)

    storeName.contains("Fanatical", ignoreCase = true) || storeName.contains("GOG", ignoreCase = true) ->
        stringResource(Res.string.detail_drm_free_key)

    else -> stringResource(Res.string.detail_standard_edition)
}

internal fun storeCardAlpha(isSelected: Boolean, isLowest: Boolean, isDiscounted: Boolean): Float = when {
    isSelected || isLowest -> DetailTokens.ALPHA_CARD_FEATURED
    isDiscounted -> DetailTokens.ALPHA_CARD_DISCOUNT
    else -> DetailTokens.ALPHA_CARD_RETAIL
}

internal fun storeBorderColor(isSelected: Boolean, isLowest: Boolean, isDiscounted: Boolean): Color = when {
    isSelected -> StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_GLOW_BORDER)
    isLowest -> StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_BADGE_BORDER)
    isDiscounted -> StitchColors.PurpleBorderMedium
    else -> StitchColors.PurpleBorderSubtle
}

internal fun Modifier.storeRowPadding(isFeatured: Boolean): Modifier = if (isFeatured) {
    padding(DetailTokens.storeCardFeaturedPadding)
} else {
    padding(
        horizontal = DetailTokens.storeCardCompactHorizontalPadding,
        vertical = DetailTokens.storeCardCompactVerticalPadding,
    )
}

@Composable
internal fun recordLowSubtitle(
    isAtLow: Boolean,
    lowCents: Long?,
    currCents: Long?,
    formatPrice: (String) -> String,
): String = when {
    isAtLow -> stringResource(Res.string.detail_at_record_low)

    lowCents != null && currCents != null ->
        stringResource(Res.string.detail_above_record_low, formatPrice((currCents - lowCents).asPrice()))

    else -> stringResource(Res.string.detail_at_record_low)
}

@Composable
internal fun trendValueLabel(history: List<PriceObservation>, formatPrice: (String) -> String): String {
    if (history.size < 2) return stringResource(Res.string.detail_trend_unchanged)
    val prev = priceCents(history[history.lastIndex - 1].priceUsd.toString())
    val curr = priceCents(history.last().priceUsd.toString())
    if (prev == null || curr == null || curr == prev) return stringResource(Res.string.detail_trend_unchanged)
    val delta = curr - prev
    return if (delta < 0) "-${formatPrice(abs(delta).asPrice())}" else "+${formatPrice(delta.asPrice())}"
}

internal fun trendTimeLabel(history: List<PriceObservation>): String {
    val latest = history.lastOrNull()?.observedAt ?: return "Live UTC"
    val iso = Instant.fromEpochMilliseconds(latest).toString()
    return if (iso.length >= DetailTokens.TIME_SUBSTRING_END) {
        "${iso.substring(DetailTokens.TIME_SUBSTRING_START, DetailTokens.TIME_SUBSTRING_END)} UTC"
    } else {
        "Live UTC"
    }
}
