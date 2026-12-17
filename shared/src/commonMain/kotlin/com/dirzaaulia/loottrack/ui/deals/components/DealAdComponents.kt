package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.dirzaaulia.loottrack.theme.AmberAccent
import com.dirzaaulia.loottrack.ui.components.BannerAd
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.components.nativeAdsSupported
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.ad_hero_cta
import loottrack.shared.generated.resources.ad_hero_rating
import loottrack.shared.generated.resources.ad_hero_subtitle
import loottrack.shared.generated.resources.ad_hero_title
import loottrack.shared.generated.resources.ad_sponsored_badge
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HeroAdContent(modifier: Modifier = Modifier) {
    if (isAdsDisabledGlobal) return
    Surface(
        modifier = modifier.fillMaxWidth().height(DealCardTokens.heroAdHeight),
        shape = RoundedCornerShape(DealCardTokens.heroCorner),
        color = Color.Transparent,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.heroAdBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(listOf(DealCardTokens.heroAdBgStart, DealCardTokens.heroAdBgEnd)),
                ),
        ) {
            HeroSponsoredFallback(compact = false, modifier = Modifier.fillMaxSize().padding(DealCardTokens.padding))
            if (nativeAdsSupported) BannerAd(Modifier.fillMaxSize())
        }
    }
}

@Composable
internal fun FlashAdContent(modifier: Modifier = Modifier) {
    if (isAdsDisabledGlobal) return
    Surface(
        modifier = modifier.width(DealCardTokens.flashWidth).height(DealCardTokens.flashAdHeight),
        shape = RoundedCornerShape(DealCardTokens.cardCorner),
        color = Color.Transparent,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.heroAdBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(listOf(DealCardTokens.heroAdBgStart, DealCardTokens.heroAdBgEnd)),
                ),
        ) {
            HeroSponsoredFallback(
                compact = true,
                modifier = Modifier.fillMaxSize().padding(DealCardTokens.cardPadding),
            )
            if (nativeAdsSupported) BannerAd(Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun HeroSponsoredFallback(compact: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SponsoredPill(
                text = stringResource(Res.string.ad_sponsored_badge),
                bg = DealCardTokens.sponsoredAmberBg,
                border = DealCardTokens.sponsoredAmberBorder,
                color = AmberAccent,
            )
            Text(
                text = stringResource(Res.string.ad_hero_rating),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HeroSponsoredBody(compact = compact)
    }
}

@Composable
private fun HeroSponsoredBody(compact: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(DealCardTokens.compactSpacing)) {
        Text(
            text = stringResource(Res.string.ad_hero_title),
            style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(Res.string.ad_hero_subtitle),
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
            Text(
                text = stringResource(Res.string.ad_hero_cta),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(
                    horizontal = DealCardTokens.padding,
                    vertical = DealCardTokens.badgeVertical,
                ),
            )
        }
    }
}
