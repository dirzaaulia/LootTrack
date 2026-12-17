package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.dirzaaulia.loottrack.ui.adaptive.AdaptiveNavigationLayout
import com.dirzaaulia.loottrack.ui.components.AbstractFloatingBottomBar
import com.dirzaaulia.loottrack.ui.components.AdaptiveNavRail
import com.dirzaaulia.loottrack.viewmodel.DealsUiState

@Composable
internal fun DealsShell(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    dark: Boolean,
    toggleTheme: () -> Unit,
    navLayout: AdaptiveNavigationLayout,
    sidebar: Boolean,
    columns: Int,
) {
    val wide = navLayout == AdaptiveNavigationLayout.TopBar
    Box(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
            if (navLayout == AdaptiveNavigationLayout.NavigationRail) {
                AdaptiveNavRail(
                    selectedIndex = overlays.navIndex,
                    onSelect = { overlays.navIndex = it },
                )
            }
            Column(Modifier.weight(1f).fillMaxSize()) {
                DealsHeader(state, callbacks, overlays, dark, toggleTheme, wide)
                Row(Modifier.weight(1f)) {
                    DealsTab(state, callbacks, overlays, wide, sidebar, columns, Modifier.weight(1f))
                    if (sidebar && overlays.navIndex == 0) DealsSidebar(state, callbacks)
                }
            }
        }
        if (navLayout == AdaptiveNavigationLayout.BottomBar) {
            Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(DealsLayoutTokens.medium)) {
                AbstractFloatingBottomBar(
                    selectedIndex = overlays.navIndex,
                    onSelect = { overlays.navIndex = it },
                )
            }
        }
    }
}

@Composable
private fun DealsTab(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    overlays: DealsOverlays,
    wide: Boolean,
    sidebar: Boolean,
    columns: Int,
    modifier: Modifier = Modifier,
) {
    val currentState by rememberUpdatedState(state)
    val currentCallbacks by rememberUpdatedState(callbacks)
    val currentWide by rememberUpdatedState(wide)
    val currentSidebar by rememberUpdatedState(sidebar)
    val currentColumns by rememberUpdatedState(columns)
    // Navigation retains entries; their content must read current values from snapshot state.
    Column(modifier.fillMaxSize()) {
        NavDisplay(
            backStack = overlays.backStack,
            onBack = { if (overlays.backStack.size > 1) overlays.backStack.removeAt(overlays.backStack.lastIndex) },
            entryProvider = { key ->
                NavEntry(key) {
                    DealsDestinationContent(
                        key as DealsDestination,
                        currentState,
                        currentCallbacks,
                        overlays,
                        currentWide,
                        currentSidebar,
                        currentColumns,
                    )
                }
            },
        )
    }
}
