package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.steam_library_private
import loottrack.shared.generated.resources.steam_library_unavailable
import loottrack.shared.generated.resources.steam_profile_missing
import loottrack.shared.generated.resources.wishlist_empty
import loottrack.shared.generated.resources.wishlist_error
import loottrack.shared.generated.resources.wishlist_imported
import loottrack.shared.generated.resources.wishlist_progress
import loottrack.shared.generated.resources.wishlist_reading
import loottrack.shared.generated.resources.wishlist_source
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistStatus(state: WishlistUiState) {
    Column {
        if (state.isSyncing) {
            LinearProgressIndicator()
            Text(
                if (state.total == 0) {
                    stringResource(Res.string.wishlist_reading)
                } else {
                    stringResource(Res.string.wishlist_progress, state.processed, state.total)
                },
            )
        }
        if (state.hasError) {
            val message = when (state.accessError) {
                "STEAM_API_KEY_REQUIRED" -> Res.string.steam_library_unavailable
                "STEAM_LIBRARY_PRIVATE" -> Res.string.steam_library_private
                "STEAM_PROFILE_NOT_FOUND" -> Res.string.steam_profile_missing
                else -> Res.string.wishlist_error
            }
            Text(stringResource(message), color = MaterialTheme.colorScheme.error)
        }
        if (state.emptyOrPrivate) {
            Text(stringResource(Res.string.wishlist_empty))
        } else if (!state.isSyncing) {
            state.imported?.let {
                Text(pluralStringResource(Res.plurals.wishlist_imported, it, it))
            }
        }
        state.games.firstOrNull()?.let {
            Text(stringResource(Res.string.wishlist_source, it.steamId), style = MaterialTheme.typography.bodySmall)
        }
    }
}
