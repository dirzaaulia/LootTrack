package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.dirzaaulia.loottrack.model.SteamWishlistGame
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.wishlist_beats_steam
import loottrack.shared.generated.resources.wishlist_best_price
import loottrack.shared.generated.resources.wishlist_no_offer
import loottrack.shared.generated.resources.wishlist_steam_price
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistPrices(game: SteamWishlistGame, formatPrice: (String) -> String) {
    Column {
        val price = game.priceUsd
        if (price == null) {
            Text(stringResource(Res.string.wishlist_no_offer), style = MaterialTheme.typography.bodySmall)
        } else {
            Text(stringResource(Res.string.wishlist_best_price, formatPrice(price)))
        }
        game.steamPriceUsd?.let {
            Text(stringResource(Res.string.wishlist_steam_price, formatPrice(it)))
        }
        if (game.beatsSteam) {
            Text(stringResource(Res.string.wishlist_beats_steam), color = MaterialTheme.colorScheme.primary)
        }
    }
}
