package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.steam_import_library
import loottrack.shared.generated.resources.steam_use_connected
import loottrack.shared.generated.resources.wishlist_cancel
import loottrack.shared.generated.resources.wishlist_sync
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistImportActions(state: WishlistUiState, onAction: (WishlistAction) -> Unit) {
    Column {
        if (state.connectedSteamId != null) {
            TextButton(
                onClick = { onAction(WishlistAction.UseConnectedProfile) },
                enabled = !state.isSyncing,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) { Text(stringResource(Res.string.steam_use_connected)) }
        }
        Row {
            Button(
                onClick = { onAction(WishlistAction.Sync) },
                enabled = state.validSteamId && !state.isSyncing,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) { Text(stringResource(Res.string.wishlist_sync)) }
            TextButton(
                onClick = { onAction(WishlistAction.ImportLibrary) },
                enabled = state.validSteamId && !state.isSyncing,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) { Text(stringResource(Res.string.steam_import_library)) }
        }
        if (state.isSyncing) {
            TextButton(
                onClick = { onAction(WishlistAction.Cancel) },
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) { Text(stringResource(Res.string.wishlist_cancel)) }
        }
    }
}
