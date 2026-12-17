package com.dirzaaulia.loottrack.ui.deals.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dirzaaulia.loottrack.model.SavedAlert
import com.dirzaaulia.loottrack.theme.EmeraldAccent
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.watchlist_armed
import loottrack.shared.generated.resources.watchlist_delete
import loottrack.shared.generated.resources.watchlist_delete_description
import loottrack.shared.generated.resources.watchlist_edit_target
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavedAlertCard(
    alert: SavedAlert,
    formatPrice: (String) -> String,
    onDelete: (SavedAlert) -> Unit,
    modifier: Modifier = Modifier,
    showEmail: Boolean = true,
    onEditTarget: ((SavedAlert) -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(SavedTokens.cardCorner),
        color = SavedTokens.obsidian850,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.cardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(SavedTokens.padding),
            verticalArrangement = Arrangement.spacedBy(SavedTokens.compactSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SavedTokens.spacing),
                verticalAlignment = Alignment.Top,
            ) {
                AlertArtworkThumbnail(thumb = alert.thumb)
                AlertBody(
                    alert = alert,
                    formatPrice = formatPrice,
                    showEmail = showEmail,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(color = SavedTokens.obsidian700)
            AlertCardFooter(alert = alert, onDelete = onDelete, onEditTarget = onEditTarget)
        }
    }
}

@Composable
private fun AlertArtworkThumbnail(thumb: String) {
    Surface(
        shape = RoundedCornerShape(SavedTokens.innerCorner),
        color = SavedTokens.obsidian800,
        border = BorderStroke(SavedTokens.borderWidth, SavedTokens.obsidian700),
        modifier = Modifier.size(width = SavedTokens.thumbWidth, height = SavedTokens.thumbHeight),
    ) {
        Box(Modifier.fillMaxSize()) {
            AsyncImage(thumb, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Surface(
                shape = CircleShape,
                color = SavedTokens.obsidian900,
                modifier = Modifier.align(Alignment.TopStart).padding(SavedTokens.tightSpacing),
            ) {
                Box(Modifier.size(SavedTokens.dotSize).background(EmeraldAccent, CircleShape))
            }
            Surface(
                shape = RoundedCornerShape(SavedTokens.badgeCorner),
                color = SavedTokens.obsidian900.copy(alpha = SavedTokens.STEAM_OVERLAY_ALPHA),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(SavedTokens.tightSpacing),
            ) {
                Text(
                    text = "Steam",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = SavedTokens.cyan,
                    modifier = Modifier.padding(vertical = 1.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun AlertBody(
    alert: SavedAlert,
    formatPrice: (String) -> String,
    showEmail: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = alert.gameTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f).padding(end = SavedTokens.tightSpacing),
            )
            Surface(shape = RoundedCornerShape(SavedTokens.badgeCorner), color = SavedTokens.obsidian700) {
                Text(
                    text = "PC (Steam)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        AlertPriceTargets(alert = alert, formatPrice = formatPrice)
        AlertProgressBar(alert = alert, formatPrice = formatPrice)
        if (showEmail && alert.userEmail.isNotBlank()) {
            AlertEmailRow(email = alert.userEmail)
        }
    }
}

@Composable
private fun AlertCardFooter(alert: SavedAlert, onDelete: (SavedAlert) -> Unit, onEditTarget: ((SavedAlert) -> Unit)?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlertArmedStatus()
        AlertActionButtons(alert = alert, onDelete = onDelete, onEditTarget = onEditTarget)
    }
}

@Composable
private fun AlertArmedStatus() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SavedTokens.tightSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(SavedTokens.dotSize).background(EmeraldAccent, CircleShape))
        Text(
            text = stringResource(Res.string.watchlist_armed),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = EmeraldAccent,
        )
    }
}

@Composable
private fun AlertActionButtons(
    alert: SavedAlert,
    onDelete: (SavedAlert) -> Unit,
    onEditTarget: ((SavedAlert) -> Unit)?,
) {
    val description = stringResource(Res.string.watchlist_delete_description, alert.gameTitle)
    Row(horizontalArrangement = Arrangement.spacedBy(SavedTokens.compactSpacing)) {
        Surface(
            onClick = { onDelete(alert) },
            shape = RoundedCornerShape(SavedTokens.badgeCorner),
            color = Color.Transparent,
            modifier = Modifier.semantics { contentDescription = description },
        ) {
            Text(
                text = stringResource(Res.string.watchlist_delete),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        if (onEditTarget != null) {
            Surface(
                onClick = { onEditTarget(alert) },
                shape = RoundedCornerShape(SavedTokens.badgeCorner),
                color = SavedTokens.obsidian700,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(
                    text = stringResource(Res.string.watchlist_edit_target),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}
