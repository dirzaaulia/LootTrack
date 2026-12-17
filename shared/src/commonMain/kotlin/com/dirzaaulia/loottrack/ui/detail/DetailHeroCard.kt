package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import coil3.compose.AsyncImage
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.model.GameDealInfo
import com.dirzaaulia.loottrack.model.SteamDeckStatus
import com.dirzaaulia.loottrack.ui.prices.PriceComparison
import com.dirzaaulia.loottrack.ui.prices.asPrice
import com.dirzaaulia.loottrack.ui.prices.priceComparison
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_discount_off
import loottrack.shared.generated.resources.detail_save_summary
import loottrack.shared.generated.resources.detail_selected_offer_prefix
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HeroOfferCard(
    deal: CheapSharkDeal,
    selectedOffer: GameDealInfo?,
    selectedStoreName: String,
    formatPrice: (String) -> String,
    deckStatus: SteamDeckStatus? = null,
    isAllTimeLow: Boolean = false,
) {
    val currentPrice = selectedOffer?.price ?: deal.salePrice
    val retailPrice = selectedOffer?.retailPrice ?: deal.normalPrice
    val comp = priceComparison(currentPrice, retailPrice)
    Box(Modifier.fillMaxWidth()) {
        ImmersiveBannerBackdrop(
            thumbUrl = deal.thumb,
            title = deal.title,
            modifier = Modifier.fillMaxWidth().height(DetailTokens.heroBannerHeight),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = DetailTokens.heroBannerContentTop,
                    start = DetailTokens.contentHorizontalPadding,
                    end = DetailTokens.contentHorizontalPadding,
                    bottom = DetailTokens.compactSpacing,
                ),
            verticalArrangement = Arrangement.spacedBy(DetailTokens.heroSectionSpacing),
        ) {
            HeroBannerBadges(
                discount = comp?.discount ?: 0,
                isAllTimeLow = isAllTimeLow,
                deckStatus = deckStatus ?: deal.deckStatus,
            )
            HeroGameSummary(
                title = deal.title,
                storeName = selectedStoreName,
            )
            HeroPricePanel(currentPrice, retailPrice, comp, formatPrice)
        }
    }
}

@Composable
private fun ImmersiveBannerBackdrop(thumbUrl: String, title: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(StitchColors.SurfaceElevated)) {
        AsyncImage(
            model = thumbUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0.0f to Color.Black.copy(alpha = DetailTokens.HERO_BANNER_TOP_SCRIM),
                    DetailTokens.HERO_BANNER_STOP_CLEAR to Color.Transparent,
                    DetailTokens.HERO_BANNER_STOP_FADE to StitchColors.Midnight.copy(
                        alpha = DetailTokens.HERO_BANNER_SCRIM_MID,
                    ),
                    1.0f to StitchColors.Midnight,
                ),
            ),
        )
        HeroAmbientGlow(Modifier.fillMaxSize())
    }
}

@Composable
private fun HeroAmbientGlow(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radiusPx = DetailTokens.heroGlowRadius.toPx()
        val pink = listOf(StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_GLOW_PINK), Color.Transparent)
        val violet = listOf(StitchColors.NeonViolet.copy(alpha = DetailTokens.ALPHA_GLOW_VIOLET), Color.Transparent)
        val topRight = Offset(size.width, 0f)
        val bottomLeft = Offset(0f, size.height)
        drawCircle(Brush.radialGradient(pink, topRight, radiusPx), radiusPx, topRight)
        drawCircle(Brush.radialGradient(violet, bottomLeft, radiusPx), radiusPx, bottomLeft)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroBannerBadges(discount: Int, isAllTimeLow: Boolean, deckStatus: SteamDeckStatus?) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(DetailTokens.storeSectionSpacing),
        verticalArrangement = Arrangement.spacedBy(DetailTokens.badgeSpacing),
    ) {
        if (discount > 0) {
            DiscountHighlightPill(discount = discount)
        }
        if (isAllTimeLow) {
            AllTimeLowBadge()
        } else {
            LimitedTimeBadge()
        }
        HeroBadgesRow(deckStatus = deckStatus)
    }
}

@Composable
private fun DiscountHighlightPill(discount: Int) {
    Surface(
        color = StitchColors.NeonPink,
        shape = RoundedCornerShape(DetailTokens.badgeCornerRadius),
    ) {
        Text(
            text = stringResource(Res.string.detail_discount_off, discount),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontBadge),
            fontWeight = FontWeight.Black,
            color = Color.White,
            modifier = Modifier.padding(DetailTokens.badgeHorizontalPadding, DetailTokens.badgeVerticalPadding),
        )
    }
}

@Composable
private fun HeroGameSummary(title: String, storeName: String) {
    Column(verticalArrangement = Arrangement.spacedBy(DetailTokens.compactSpacing)) {
        val titleStyle = MaterialTheme.typography.titleLarge.copy(
            fontSize = DetailTokens.fontHeroTitle,
            lineHeight = DetailTokens.heroTitleLineHeight,
            letterSpacing = DetailTokens.trackingTight,
        )
        Text(
            text = title,
            style = titleStyle,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        val prefix = stringResource(Res.string.detail_selected_offer_prefix)
        Text(
            text = buildAnnotatedString {
                append(prefix)
                withStyle(SpanStyle(color = StitchColors.NeonPink, fontWeight = FontWeight.SemiBold)) {
                    append(storeName)
                }
            },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = DetailTokens.fontBody),
            color = StitchColors.Slate200,
        )
    }
}

@Composable
private fun HeroPricePanel(
    currentPrice: String,
    retailPrice: String,
    comp: PriceComparison?,
    formatPrice: (String) -> String,
) {
    Surface(
        color = StitchColors.SurfaceCard.copy(alpha = DetailTokens.ALPHA_CARD_FEATURED),
        shape = RoundedCornerShape(DetailTokens.heroCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, StitchColors.PurpleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(DetailTokens.heroPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeroPriceValues(currentPrice, retailPrice, comp, formatPrice)
            if (comp != null && comp.saved > 0) {
                val savedStr = formatPrice(comp.saved.asPrice())
                val saveStr = stringResource(Res.string.detail_save_summary, "${comp.discount}%", savedStr)
                val saveColor = StitchColors.Pink400.copy(alpha = DetailTokens.ALPHA_CARD_FEATURED)
                Text(saveStr, color = saveColor, fontSize = DetailTokens.fontBadge, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun HeroPriceValues(
    currentPrice: String,
    retailPrice: String,
    comp: PriceComparison?,
    formatPrice: (String) -> String,
) {
    val priceBrush = Brush.horizontalGradient(listOf(StitchColors.NeonPink, StitchColors.Rose400, StitchColors.Pink300))
    val priceStyle = MaterialTheme.typography.headlineMedium.copy(
        fontSize = DetailTokens.fontHeroPrice,
        letterSpacing = DetailTokens.trackingTight,
        brush = priceBrush,
    )
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(DetailTokens.headerSpacing),
    ) {
        Text(heroMainPrice(currentPrice, formatPrice), style = priceStyle, fontWeight = FontWeight.Black)
        if (comp != null && comp.saved > 0) {
            Text(
                formatPrice(retailPrice),
                color = StitchColors.TextMuted,
                fontSize = DetailTokens.fontBody,
                textDecoration = TextDecoration.LineThrough,
            )
        }
    }
}
