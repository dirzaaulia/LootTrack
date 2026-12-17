package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.dirzaaulia.loottrack.model.SteamWishlistGame
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.steam_owned_badge
import loottrack.shared.generated.resources.wishlist_claim
import loottrack.shared.generated.resources.wishlist_unmatched
import loottrack.shared.generated.resources.wishlist_view_steam
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistGameCard(
    game: SteamWishlistGame,
    formatPrice: (String) -> String,
    onAction: (WishlistAction) -> Unit,
    isOwned: Boolean = false,
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(WishlistTokens.padding),
            verticalArrangement = Arrangement.spacedBy(WishlistTokens.spacing),
        ) {
            WishlistGameTitle(game)
            if (isOwned) Text(stringResource(Res.string.steam_owned_badge), style = MaterialTheme.typography.labelSmall)
            WishlistPrices(game, formatPrice)
            Row {
                game.dealId?.let { dealId ->
                    TextButton(
                        onClick = { onAction(WishlistAction.Claim(dealId)) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) { Text(stringResource(Res.string.wishlist_claim)) }
                }
                TextButton(
                    onClick = { onAction(WishlistAction.OpenSteam(game.appId)) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) { Text(stringResource(Res.string.wishlist_view_steam)) }
            }
        }
    }
}

@Composable
private fun WishlistGameTitle(game: SteamWishlistGame) {
    Row(horizontalArrangement = Arrangement.spacedBy(WishlistTokens.spacing)) {
        if (game.thumb.isNotBlank()) {
            AsyncImage(
                model = game.thumb,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(WishlistTokens.cover),
            )
        }
        Text(
            game.title.ifBlank { stringResource(Res.string.wishlist_unmatched, game.appId.toString()) },
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
