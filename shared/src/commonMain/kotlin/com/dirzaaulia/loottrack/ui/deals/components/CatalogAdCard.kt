package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.dirzaaulia.loottrack.theme.CyanAccent
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import com.dirzaaulia.loottrack.ui.components.BannerAd
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.components.nativeAdsSupported
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.ad_attribution
import loottrack.shared.generated.resources.ad_catalog_cta
import loottrack.shared.generated.resources.ad_catalog_discount
import loottrack.shared.generated.resources.ad_catalog_price
import loottrack.shared.generated.resources.ad_catalog_subtitle
import loottrack.shared.generated.resources.ad_catalog_title
import loottrack.shared.generated.resources.ad_sponsored_badge
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CatalogAdContent(modifier: Modifier = Modifier) {
    if (isAdsDisabledGlobal) return
    Surface(
        modifier = modifier.fillMaxWidth().heightIn(min = DealCardTokens.gridAdHeight),
        shape = RoundedCornerShape(DealCardTokens.cardCorner),
        color = DealCardTokens.catalogSurface,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.catalogAdBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(DealCardTokens.catalogAdBgStart, DealCardTokens.catalogSurface)),
                ),
        ) {
            CatalogSponsoredRow(Modifier.fillMaxWidth().padding(DealCardTokens.cardPadding))
            if (nativeAdsSupported) BannerAd(Modifier.matchParentSize())
        }
    }
}

@Composable
private fun CatalogSponsoredRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(DealCardTokens.spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(DealCardTokens.catalogAdThumbSize)
                .clip(RoundedCornerShape(DealCardTokens.catalogThumbCorner))
                .background(DealCardTokens.sponsoredCyanBg),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.ad_attribution).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = CyanAccent,
            )
        }
        CatalogSponsoredDetails(Modifier.weight(1f))
        CatalogSponsoredCta()
    }
}

@Composable
private fun CatalogSponsoredDetails(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(DealCardTokens.tightSpacing)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(DealCardTokens.badgeSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.ad_catalog_title),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            SponsoredPill(
                text = stringResource(Res.string.ad_sponsored_badge),
                bg = DealCardTokens.sponsoredCyanBg,
                border = DealCardTokens.sponsoredCyanBorder,
                color = CyanAccent,
            )
            SponsoredPill(
                text = stringResource(Res.string.ad_catalog_discount),
                bg = DealCardTokens.emeraldBadgeBg,
                border = DealCardTokens.emeraldBadgeBorder,
                color = EmeraldAccent,
            )
        }
        Text(
            text = stringResource(Res.string.ad_catalog_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CatalogSponsoredCta() {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(DealCardTokens.tightSpacing),
    ) {
        Text(
            text = stringResource(Res.string.ad_catalog_price),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Surface(
            shape = RoundedCornerShape(DealCardTokens.badgeCorner),
            color = DealCardTokens.sponsoredCyanBg,
            border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.sponsoredCyanBorder),
        ) {
            Text(
                text = stringResource(Res.string.ad_catalog_cta),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = CyanAccent,
                modifier = Modifier.padding(
                    horizontal = DealCardTokens.badgeHorizontal,
                    vertical = DealCardTokens.smallBadgeVertical,
                ),
            )
        }
    }
}

@Composable
internal fun SponsoredPill(text: String, bg: Color, border: Color, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(DealCardTokens.badgeCorner),
        color = bg,
        border = BorderStroke(DealCardTokens.borderWidth, border),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(
                horizontal = DealCardTokens.smallBadgeHorizontal,
                vertical = DealCardTokens.smallBadgeVertical,
            ),
        )
    }
}
