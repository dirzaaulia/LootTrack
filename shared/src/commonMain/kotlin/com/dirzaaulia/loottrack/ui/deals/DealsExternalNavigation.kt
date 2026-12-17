package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

@Composable
internal fun HandleGiveawaysRequest(open: Boolean, onConsume: () -> Unit, overlays: DealsOverlays) {
    val handled by rememberUpdatedState(onConsume)
    LaunchedEffect(open, overlays) {
        if (open) {
            overlays.navIndex = GIVEAWAYS_TAB_INDEX
            handled()
        }
    }
}
