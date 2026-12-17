package com.dirzaaulia.loottrack.ui.wishlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.steam_hide_owned
import loottrack.shared.generated.resources.steam_library_count
import loottrack.shared.generated.resources.steam_library_source
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistLibraryControls(state: WishlistUiState, onAction: (WishlistAction) -> Unit) {
    Column {
        if (state.librarySteamId.isNotBlank()) {
            Text(stringResource(Res.string.steam_library_source, state.librarySteamId))
            Text(pluralStringResource(Res.plurals.steam_library_count, state.ownedIds.size, state.ownedIds.size))
        }
        Row(
            Modifier.minimumInteractiveComponentSize().toggleable(
                value = state.hideOwned,
                role = Role.Checkbox,
                onValueChange = { onAction(WishlistAction.HideOwned(it)) },
            ),
        ) {
            Checkbox(checked = state.hideOwned, onCheckedChange = null)
            Text(stringResource(Res.string.steam_hide_owned))
        }
    }
}
