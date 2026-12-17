package com.dirzaaulia.loottrack.ui.deals

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

internal const val GIVEAWAYS_TAB_INDEX = 3

@Serializable
internal sealed interface DealsDestination : NavKey {
    @Serializable data object Catalog : DealsDestination

    @Serializable data object Watchlist : DealsDestination

    @Serializable data object Info : DealsDestination

    @Serializable data object Giveaways : DealsDestination
}
