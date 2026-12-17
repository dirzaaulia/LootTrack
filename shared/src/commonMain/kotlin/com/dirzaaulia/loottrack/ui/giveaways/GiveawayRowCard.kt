package com.dirzaaulia.loottrack.ui.giveaways

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.dirzaaulia.loottrack.model.Giveaway
import com.dirzaaulia.loottrack.theme.AmberAccent
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.giveaways_100_off
import loottrack.shared.generated.resources.giveaways_claim_short
import loottrack.shared.generated.resources.giveaways_ends
import loottrack.shared.generated.resources.giveaways_free_forever
import loottrack.shared.generated.resources.giveaways_total_value_label
import loottrack.shared.generated.resources.giveaways_worth
import loottrack.shared.generated.resources.price_free
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GiveawaysValueSummary(worth: String) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.tightSpacing)) {
            Text(
                text = stringResource(Res.string.giveaways_total_value_label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = stringResource(Res.string.giveaways_worth, worth),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
                Text(
                    text = stringResource(Res.string.giveaways_100_off),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GiveawaysTokens.neonPinkLight,
                )
            }
        }
        GiftBadgeBox()
    }
}

@Composable
internal fun GiveawayCard(giveaway: Giveaway, onClaim: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClaim,
        shape = RoundedCornerShape(GiveawaysTokens.cardCorner),
        color = GiveawaysTokens.obsidian850,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(GiveawaysTokens.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GiveawayRowThumbnail(imageUrl = giveaway.imageUrl)
            GiveawayRowDetails(giveaway = giveaway, onClaim = onClaim, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun GiveawayRowThumbnail(imageUrl: String) {
    Surface(
        shape = RoundedCornerShape(GiveawaysTokens.innerCorner),
        color = GiveawaysTokens.obsidian800,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
        modifier = Modifier.size(GiveawaysTokens.rowThumbSize),
    ) {
        Box(Modifier.fillMaxSize()) {
            AsyncImage(imageUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Surface(
                shape = RoundedCornerShape(GiveawaysTokens.badgeCorner),
                color = GiveawaysTokens.neonPink,
                modifier = Modifier.align(Alignment.TopStart).padding(GiveawaysTokens.tightSpacing),
            ) {
                val pad = Modifier.padding(
                    horizontal = GiveawaysTokens.smallBadgeHorizontal,
                    vertical = GiveawaysTokens.smallBadgeVertical,
                )
                Text(
                    text = stringResource(Res.string.giveaways_100_off),
                    modifier = pad,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun GiveawayRowDetails(giveaway: Giveaway, onClaim: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.tightSpacing)) {
        GiveawayRowMeta(platform = giveaway.primaryPlatform(), endsAt = giveaway.endsAt)
        Text(
            text = giveaway.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = giveaway.description,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        GiveawayRowFooter(worth = giveaway.formattedWorth(), onClaim = onClaim)
    }
}

@Composable
private fun GiveawayRowMeta(platform: String, endsAt: String?) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = RoundedCornerShape(GiveawaysTokens.badgeCorner), color = GiveawaysTokens.obsidian700) {
            val pad = Modifier.padding(
                horizontal = GiveawaysTokens.smallBadgeHorizontal,
                vertical = GiveawaysTokens.smallBadgeVertical,
            )
            Text(
                text = platform,
                modifier = pad,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = GiveawaysTokens.cyanText,
            )
        }
        val endText = endsAt?.let { stringResource(Res.string.giveaways_ends, it) }
            ?: stringResource(Res.string.giveaways_free_forever)
        Text(
            text = endText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = if (endsAt != null) AmberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GiveawayRowFooter(worth: String?, onClaim: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = GiveawaysTokens.tightSpacing),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.price_free),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = GiveawaysTokens.neonPinkLight,
            )
            if (worth != null) {
                Text(
                    text = worth,
                    style = MaterialTheme.typography.labelSmall,
                    textDecoration = TextDecoration.LineThrough,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        GiveawayRowClaimPill(onClaim = onClaim)
    }
}

@Composable
private fun GiveawayRowClaimPill(onClaim: () -> Unit) {
    Surface(
        onClick = onClaim,
        shape = RoundedCornerShape(GiveawaysTokens.buttonCorner),
        color = GiveawaysTokens.obsidian750,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian600),
    ) {
        val pad = Modifier.padding(
            horizontal = GiveawaysTokens.badgeHorizontal,
            vertical = GiveawaysTokens.badgeVertical,
        )
        Text(
            text = stringResource(Res.string.giveaways_claim_short),
            modifier = pad,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}
