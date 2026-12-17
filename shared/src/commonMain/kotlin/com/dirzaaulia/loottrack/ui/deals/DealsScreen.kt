package com.dirzaaulia.loottrack.ui.deals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dirzaaulia.loottrack.ui.adaptive.ScreenMatrix
import com.dirzaaulia.loottrack.utils.isWasmPlatform
import com.dirzaaulia.loottrack.viewmodel.DealsUiEffect
import com.dirzaaulia.loottrack.viewmodel.DealsUiState
import com.dirzaaulia.loottrack.viewmodel.DealsViewModel
import com.dirzaaulia.loottrack.viewmodel.formatDealPrice
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.alert_failed
import loottrack.shared.generated.resources.alert_saved
import loottrack.shared.generated.resources.price_free
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DealsScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: DealsViewModel = koinViewModel(),
    openGiveaways: Boolean = false,
    onConsumeGiveaways: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val free = stringResource(Res.string.price_free)
    val saved = stringResource(Res.string.alert_saved)
    val failed = stringResource(Res.string.alert_failed)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect {
            snackbar.showSnackbar(if (it == DealsUiEffect.AlertSaved) saved else failed)
        }
    }
    DealsRoot(
        state = state,
        callbacks = DealsCallbacks(
            onAction = viewModel::onAction,
            formatPrice = { formatDealPrice(it, state, free) },
        ),
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        snackbar = snackbar,
        openGiveaways = openGiveaways,
        onConsumeGiveaways = onConsumeGiveaways,
    )
}

@Composable
internal fun DealsRoot(
    state: DealsUiState,
    callbacks: DealsCallbacks,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    snackbar: SnackbarHostState,
    openGiveaways: Boolean = false,
    onConsumeGiveaways: () -> Unit = {},
) {
    val overlays = rememberDealsOverlays()
    HandleGiveawaysRequest(openGiveaways, onConsumeGiveaways, overlays)
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        val navLayout = ScreenMatrix.navigationLayout(maxWidth, maxHeight, isWasmPlatform)
        val sidebar = ScreenMatrix.isSidebarVisible(maxWidth)
        val useSideSheet = ScreenMatrix.isSideSheetPreferred(maxWidth, maxHeight, isWasmPlatform)
        val columns = ScreenMatrix.dealColumns(maxWidth, maxHeight, isWasmPlatform)
        Box(Modifier.fillMaxSize()) {
            DealsShell(state, callbacks, overlays, isDarkTheme, onToggleTheme, navLayout, sidebar, columns)
            SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter))
        }
        DealsFilterDrawer(state, callbacks, overlays, useSideSheet)
        DealsDetailOverlays(state, callbacks, overlays, useSideSheet)
    }
}
