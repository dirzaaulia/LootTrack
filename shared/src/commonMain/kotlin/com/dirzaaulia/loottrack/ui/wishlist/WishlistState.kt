package com.dirzaaulia.loottrack.ui.wishlist

import com.dirzaaulia.loottrack.model.SteamProfile
import com.dirzaaulia.loottrack.model.SteamProfileReference
import com.dirzaaulia.loottrack.model.SteamWishlistGame

data class WishlistUiState(
    val steamId: String = "",
    val games: List<SteamWishlistGame> = emptyList(),
    val isSyncing: Boolean = false,
    val processed: Int = 0,
    val total: Int = 0,
    val imported: Int? = null,
    val emptyOrPrivate: Boolean = false,
    val hasError: Boolean = false,
    val accessError: String? = null,
    val profile: SteamProfile? = null,
    val libraryImport: Boolean = false,
    val ownedIds: Set<Int> = emptySet(),
    val librarySteamId: String = "",
    val hideOwned: Boolean = false,
    val connectedSteamId: String? = null,
) {
    val validSteamId: Boolean get() = SteamProfileReference.parse(steamId) != null
}

sealed interface WishlistAction {
    data class EditSteamId(val value: String) : WishlistAction
    data class Claim(val dealId: String) : WishlistAction
    data class OpenSteam(val appId: Int) : WishlistAction
    data class HideOwned(val hide: Boolean) : WishlistAction
    data object UseConnectedProfile : WishlistAction
    data object ImportLibrary : WishlistAction
    data object ConfirmProfile : WishlistAction
    data object DismissProfile : WishlistAction
    data object Sync : WishlistAction
    data object Cancel : WishlistAction
}

sealed interface WishlistEffect {
    data class OpenUrl(val url: String) : WishlistEffect
}
