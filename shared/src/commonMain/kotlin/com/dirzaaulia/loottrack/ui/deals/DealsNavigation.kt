package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

private val navigationConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(DealsDestination.Catalog::class, DealsDestination.Catalog.serializer())
            subclass(DealsDestination.Watchlist::class, DealsDestination.Watchlist.serializer())
            subclass(DealsDestination.Info::class, DealsDestination.Info.serializer())
            subclass(DealsDestination.Giveaways::class, DealsDestination.Giveaways.serializer())
        }
    }
}

@Composable
internal fun rememberDealsOverlays(): DealsOverlays {
    val stack = rememberNavBackStack(navigationConfiguration, DealsDestination.Catalog)
    return remember(stack) { DealsOverlays(stack) }
}

internal fun destinationForTab(index: Int): DealsDestination = when (index) {
    1 -> DealsDestination.Watchlist
    2 -> DealsDestination.Info
    GIVEAWAYS_TAB_INDEX -> DealsDestination.Giveaways
    else -> DealsDestination.Catalog
}

internal val DealsDestination.tabIndex: Int get() = when (this) {
    DealsDestination.Catalog -> 0
    DealsDestination.Watchlist -> 1
    DealsDestination.Info -> 2
    DealsDestination.Giveaways -> GIVEAWAYS_TAB_INDEX
}
