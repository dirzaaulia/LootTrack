package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.dirzaaulia.loottrack.model.CheapSharkDeal
import com.dirzaaulia.loottrack.ui.prices.priceComparison
import com.dirzaaulia.loottrack.utils.openUrl
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.deal_alert_active_for
import loottrack.shared.generated.resources.deal_alert_for
import loottrack.shared.generated.resources.deal_alert_set
import loottrack.shared.generated.resources.deal_claim
import loottrack.shared.generated.resources.deal_rating_subtitle
import loottrack.shared.generated.resources.deal_set_alert
import loottrack.shared.generated.resources.deal_steam_store
import org.jetbrains.compose.resources.stringResource

@Composable
fun AbstractFeaturedDropHero(
    deal: CheapSharkDeal,
    formattedSalePrice: String,
    formattedNormalPrice: String,
    onOpenAlertModal: (CheapSharkDeal) -> Unit,
    modifier: Modifier = Modifier,
    isAlertSet: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = { openUrl(dealClaimUrl(deal.dealId)) },
        shape = RoundedCornerShape(DealCardTokens.heroCorner),
        color = DealCardTokens.cardSurface,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.cardBorder),
    ) {
        Column {
            DealArtwork(deal, isAlertSet, Modifier.height(DealCardTokens.featuredCoverHeight))
            Column(
                modifier = Modifier.padding(DealCardTokens.padding),
                verticalArrangement = Arrangement.spacedBy(DealCardTokens.compactSpacing),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DealCardTitle(deal.title, Modifier.weight(1f))
                    SteamStoreBadge()
                }
                DealPrices(
                    formattedSalePrice,
                    formattedNormalPrice,
                    showRegular = priceComparison(deal.salePrice, deal.normalPrice)?.regular != null,
                )
                Text(
                    text = stringResource(Res.string.deal_rating_subtitle, deal.dealRating),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = DealCardTokens.cardBorder.copy(alpha = DealCardTokens.DIVIDER_ALPHA))
                FeaturedActions(deal, isAlertSet, onOpenAlertModal)
            }
        }
    }
}

@Composable
private fun SteamStoreBadge() {
    Surface(
        shape = RoundedCornerShape(DealCardTokens.badgeCorner),
        color = DealCardTokens.steamStoreBg,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.steamStoreBorder),
    ) {
        Text(
            text = stringResource(Res.string.deal_steam_store),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = DealCardTokens.badgeHorizontal,
                vertical = DealCardTokens.smallBadgeVertical,
            ),
        )
    }
}

@Composable
private fun FeaturedActions(
    deal: CheapSharkDeal,
    isAlertSet: Boolean,
    onOpenAlert: (CheapSharkDeal) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DealCardTokens.spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FeaturedAlertButton(deal = deal, isAlertSet = isAlertSet, onOpenAlert = onOpenAlert)
        FeaturedClaimButton(dealId = deal.dealId)
    }
}

@Composable
private fun RowScope.FeaturedAlertButton(
    deal: CheapSharkDeal,
    isAlertSet: Boolean,
    onOpenAlert: (CheapSharkDeal) -> Unit,
) {
    val alertDescription = stringResource(
        if (isAlertSet) Res.string.deal_alert_active_for else Res.string.deal_alert_for,
        deal.title,
    )
    Surface(
        onClick = { onOpenAlert(deal) },
        enabled = !isAlertSet,
        shape = RoundedCornerShape(DealCardTokens.buttonCorner),
        color = DealCardTokens.catalogSurface,
        border = BorderStroke(DealCardTokens.borderWidth, DealCardTokens.cardBorder),
        modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = alertDescription },
    ) {
        Box(
            modifier = Modifier.padding(vertical = DealCardTokens.buttonVerticalPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(if (isAlertSet) Res.string.deal_alert_set else Res.string.deal_set_alert),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun RowScope.FeaturedClaimButton(dealId: String) {
    Box(
        modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(DealCardTokens.buttonCorner))
            .background(
                Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, DealCardTokens.ctaPinkEnd)),
            )
            .clickable { openUrl(dealClaimUrl(dealId)) }
            .padding(vertical = DealCardTokens.buttonVerticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.deal_claim),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}
