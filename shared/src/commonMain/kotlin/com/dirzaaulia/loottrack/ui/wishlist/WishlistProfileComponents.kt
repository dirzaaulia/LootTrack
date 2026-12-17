package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.steam_confirm_import
import loottrack.shared.generated.resources.steam_confirm_profile
import loottrack.shared.generated.resources.steam_profile_id
import loottrack.shared.generated.resources.wishlist_cancel
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistProfileConfirmation(state: WishlistUiState, onAction: (WishlistAction) -> Unit) {
    val profile = state.profile ?: return
    AlertDialog(
        onDismissRequest = { onAction(WishlistAction.DismissProfile) },
        title = { Text(stringResource(Res.string.steam_confirm_profile)) },
        text = {
            Column {
                if (profile.name.isNotBlank()) Text(profile.name)
                Text(stringResource(Res.string.steam_profile_id, profile.steamId))
            }
        },
        confirmButton = {
            TextButton(onClick = { onAction(WishlistAction.ConfirmProfile) }) {
                Text(stringResource(Res.string.steam_confirm_import))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(WishlistAction.DismissProfile) }) {
                Text(stringResource(Res.string.wishlist_cancel))
            }
        },
    )
}
