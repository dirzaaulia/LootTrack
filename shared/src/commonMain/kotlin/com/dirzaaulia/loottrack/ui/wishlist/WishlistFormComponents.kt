package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.wishlist_hint
import loottrack.shared.generated.resources.wishlist_id
import loottrack.shared.generated.resources.wishlist_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistForm(state: WishlistUiState, onAction: (WishlistAction) -> Unit) {
    Column {
        Text(stringResource(Res.string.wishlist_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(Res.string.wishlist_hint), style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = state.steamId,
            onValueChange = { onAction(WishlistAction.EditSteamId(it)) },
            label = { Text(stringResource(Res.string.wishlist_id)) },
            singleLine = true,
            enabled = !state.isSyncing,
            modifier = Modifier.fillMaxWidth(),
        )
        WishlistImportActions(state, onAction)
        WishlistLibraryControls(state, onAction)
    }
}
