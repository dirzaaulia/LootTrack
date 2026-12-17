package com.dirzaaulia.loottrack.ui.giveaways

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.dirzaaulia.loottrack.model.Giveaway
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.giveaways_claim
import loottrack.shared.generated.resources.giveaways_featured_label
import loottrack.shared.generated.resources.giveaways_free_to_keep
import loottrack.shared.generated.resources.giveaways_limited_time
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GiveawaySpotlightSection(giveaway: Giveaway, onClaim: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "★ ${stringResource(Res.string.giveaways_featured_label)}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = GiveawaysTokens.neonPinkLight,
            )
            Text(
                text = stringResource(Res.string.giveaways_limited_time),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            onClick = onClaim,
            shape = RoundedCornerShape(GiveawaysTokens.cardCorner),
            color = GiveawaysTokens.obsidian850,
            border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                GiveawaySpotlightBanner(giveaway = giveaway)
                GiveawaySpotlightBody(giveaway = giveaway, onClaim = onClaim)
            }
        }
    }
}

@Composable
private fun GiveawaySpotlightBanner(giveaway: Giveaway) {
    Box(Modifier.fillMaxWidth().height(GiveawaysTokens.spotlightHeight)) {
        AsyncImage(giveaway.imageUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        val gradient = Brush.verticalGradient(listOf(Color.Transparent, GiveawaysTokens.obsidian850))
        Box(Modifier.fillMaxSize().background(gradient))
        SpotlightTopBadges(
            platform = giveaway.primaryPlatform(),
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(GiveawaysTokens.itemSpacing),
        )
    }
}

@Composable
private fun SpotlightTopBadges(platform: String, modifier: Modifier = Modifier) {
    val pad = Modifier.padding(
        horizontal = GiveawaysTokens.badgeHorizontal,
        vertical = GiveawaysTokens.badgeVertical,
    )
    Row(modifier, Arrangement.SpaceBetween, Alignment.CenterVertically) {
        val pinkGrad = Brush.horizontalGradient(listOf(GiveawaysTokens.neonPink, GiveawaysTokens.roseAccent))
        Box(Modifier.clip(CircleShape).background(pinkGrad).then(pad)) {
            Text(
                text = stringResource(Res.string.giveaways_free_to_keep),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
            )
        }
        Surface(
            shape = CircleShape,
            color = GiveawaysTokens.glassPillBg,
            border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.glassPillBorder),
        ) {
            Text(
                text = platform,
                modifier = pad,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GiveawaySpotlightBody(giveaway: Giveaway, onClaim: () -> Unit) {
    Column(Modifier.padding(GiveawaysTokens.contentPadding), Arrangement.spacedBy(GiveawaysTokens.itemSpacing)) {
        SpotlightTitleRow(title = giveaway.title, worth = giveaway.formattedWorth())
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
            verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.tightSpacing),
        ) {
            giveaway.platformTags().forEach { tag ->
                Surface(shape = RoundedCornerShape(GiveawaysTokens.badgeCorner), color = GiveawaysTokens.obsidian700) {
                    val pad = Modifier.padding(
                        horizontal = GiveawaysTokens.smallBadgeHorizontal,
                        vertical = GiveawaysTokens.smallBadgeVertical,
                    )
                    Text(tag, pad, style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }
        Text(
            text = giveaway.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = GiveawaysTokens.SPOTLIGHT_DESC_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        GiveawayExpirationBar(endsAt = giveaway.endsAt)
        GiveawayClaimButton(onClaim = onClaim)
    }
}

@Composable
private fun SpotlightTitleRow(title: String, worth: String?) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleMedium,
        )
        if (worth != null) {
            Text(
                text = worth,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GiveawayClaimButton(onClaim: () -> Unit) {
    val grad = Brush.horizontalGradient(listOf(GiveawaysTokens.neonPink, GiveawaysTokens.neonPinkDark))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(GiveawaysTokens.innerCorner))
            .background(grad)
            .clickable(onClick = onClaim)
            .padding(vertical = GiveawaysTokens.ctaVertical),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "${stringResource(Res.string.giveaways_claim)} ↗",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}
