package com.dirzaaulia.loottrack.ui.detail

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.ui.receipt.toReceipt
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.detail_claim_deal_on
import loottrack.shared.generated.resources.detail_claim_free_on
import loottrack.shared.generated.resources.detail_error
import loottrack.shared.generated.resources.detail_retry
import loottrack.shared.generated.resources.detail_share_receipt
import loottrack.shared.generated.resources.detail_steamdb_history
import loottrack.shared.generated.resources.detail_store_comparisons
import loottrack.shared.generated.resources.detail_tap_to_select
import loottrack.shared.generated.resources.detail_tracked_count
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StoreComparisonsHeader(totalOffers: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = DetailTokens.storeHeaderPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DetailTokens.storeSectionSpacing),
        ) {
            val titleStyle = MaterialTheme.typography.labelLarge.copy(
                fontSize = DetailTokens.fontSmall,
                letterSpacing = DetailTokens.trackingWider,
            )
            Text(
                stringResource(Res.string.detail_store_comparisons),
                style = titleStyle,
                fontWeight = FontWeight.Bold,
                color = StitchColors.TextPurpleSub.copy(alpha = DetailTokens.ALPHA_CARD_METRIC),
            )
            Box(Modifier.size(DetailTokens.sectionDotSize).clip(CircleShape).background(StitchColors.Purple500))
            Text(
                pluralStringResource(Res.plurals.detail_tracked_count, totalOffers, totalOffers),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = DetailTokens.fontBadge),
                color = StitchColors.TextMuted,
            )
        }
        Text(
            stringResource(Res.string.detail_tap_to_select),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = DetailTokens.fontTiny),
            color = StitchColors.TextMuted,
        )
    }
}

@Composable
internal fun DetailLoadingState() {
    Box(Modifier.fillMaxWidth().height(DetailTokens.loadingHeight), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = StitchColors.NeonPink)
    }
}

@Composable
internal fun DetailError(onRetry: () -> Unit) {
    Column {
        Text(stringResource(Res.string.detail_error), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onRetry, modifier = Modifier.minimumInteractiveComponentSize()) {
            Text(stringResource(Res.string.detail_retry))
        }
    }
}

@Composable
internal fun UtilityActionButtons(deal: CheapSharkDeal, onShare: () -> Unit, onOpenUrl: (String) -> Unit) {
    val appId = deal.steamAppId?.toIntOrNull()?.takeIf { it > 0 }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = DetailTokens.utilityTopPadding),
        horizontalArrangement = Arrangement.spacedBy(DetailTokens.utilityGridSpacing),
    ) {
        UtilityButton(
            label = stringResource(Res.string.detail_steamdb_history),
            onClick = { if (appId != null) onOpenUrl("https://steamdb.info/app/$appId/#pricehistory") },
            modifier = Modifier.weight(1f),
        ) {
            ChartTrendIcon(Modifier.size(DetailTokens.utilityIconSize))
        }
        if (deal.toReceipt() != null) {
            UtilityButton(
                label = stringResource(Res.string.detail_share_receipt),
                onClick = onShare,
                modifier = Modifier.weight(1f),
            ) {
                ShareNodesIcon(Modifier.size(DetailTokens.utilityIconSize))
            }
        }
    }
}

@Composable
private fun UtilityButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = StitchColors.SurfaceCard,
        shape = RoundedCornerShape(DetailTokens.utilityCornerRadius),
        border = BorderStroke(DetailTokens.borderThin, StitchColors.PurpleBorder),
        modifier = modifier,
    ) {
        val pad = Modifier.padding(DetailTokens.utilityHorizontalPadding, DetailTokens.utilityVerticalPadding)
        val space = Arrangement.spacedBy(DetailTokens.utilityIconSpacing, Alignment.CenterHorizontally)
        Row(pad, horizontalArrangement = space, verticalAlignment = Alignment.CenterVertically) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = DetailTokens.fontSmall),
                color = StitchColors.Slate200,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun StickyDetailActionBar(
    storeName: String,
    isFree: Boolean,
    isAlertSet: Boolean,
    onToggleAlert: () -> Unit,
    onClaim: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(StitchColors.Midnight.copy(alpha = DetailTokens.ALPHA_FOOTER))) {
        val divColor = StitchColors.Purple900.copy(alpha = DetailTokens.ALPHA_BORDER_DIVIDER)
        Box(Modifier.fillMaxWidth().height(DetailTokens.borderThin).background(divColor))
        val pad = Modifier.fillMaxWidth().padding(
            start = DetailTokens.footerHorizontalPadding,
            end = DetailTokens.footerHorizontalPadding,
            top = DetailTokens.footerTopPadding,
            bottom = DetailTokens.footerBottomPadding,
        )
        Row(pad, Arrangement.spacedBy(DetailTokens.footerSpacing), Alignment.CenterVertically) {
            AlertToggleButton(isAlertSet = isAlertSet, onClick = onToggleAlert)
            ClaimDealButton(storeName = storeName, isFree = isFree, onClick = onClaim, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AlertToggleButton(isAlertSet: Boolean, onClick: () -> Unit) {
    val borderColor = if (isAlertSet) {
        StitchColors.NeonPink.copy(alpha = DetailTokens.ALPHA_BADGE_BORDER)
    } else {
        StitchColors.PurpleBorderStrong
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(DetailTokens.ctaHeight),
        shape = RoundedCornerShape(DetailTokens.ctaCornerRadius),
        color = StitchColors.SurfaceCard,
        border = BorderStroke(DetailTokens.borderThin, borderColor),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BellIcon(
                tint = if (isAlertSet) StitchColors.NeonPink else StitchColors.TextPurpleSub,
                isFilled = isAlertSet,
                modifier = Modifier.size(DetailTokens.bellIconSize),
            )
        }
    }
}

@Composable
private fun ClaimDealButton(storeName: String, isFree: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DetailTokens.ctaCornerRadius),
        color = StitchColors.NeonPink,
        modifier = modifier.height(DetailTokens.ctaHeight),
    ) {
        val grad = Brush.horizontalGradient(listOf(StitchColors.NeonPink, StitchColors.RoseGradientEnd))
        Box(Modifier.fillMaxSize().background(grad), contentAlignment = Alignment.Center) {
            val pad = Modifier.padding(horizontal = DetailTokens.footerHorizontalPadding)
            Row(pad, Arrangement.spacedBy(DetailTokens.footerSpacing), Alignment.CenterVertically) {
                val res = if (isFree) Res.string.detail_claim_free_on else Res.string.detail_claim_deal_on
                val style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = DetailTokens.fontBody,
                    letterSpacing = DetailTokens.trackingWide,
                )
                Text(
                    text = stringResource(res, storeName),
                    style = style,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ExternalLinkIcon(Modifier.size(DetailTokens.externalIconSize))
            }
        }
    }
}
