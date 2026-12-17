package com.dirzaaulia.loottrack.ui.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Notification
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.isTraySupported
import androidx.compose.ui.window.rememberTrayState
import androidx.compose.ui.window.rememberWindowState
import com.dirzaaulia.loottrack.App
import com.dirzaaulia.loottrack.data.AlertsRepository
import com.dirzaaulia.loottrack.data.DealsRepository
import loottrack.shared.generated.resources.Res
import loottrack.shared.generated.resources.app_name
import loottrack.shared.generated.resources.desktop_exit
import loottrack.shared.generated.resources.desktop_open
import loottrack.shared.generated.resources.desktop_price_message
import loottrack.shared.generated.resources.desktop_price_title
import loottrack.shared.generated.resources.logo_vector
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun ApplicationScope.LootTrackDesktopWindow(onExit: () -> Unit) {
    var visible by remember { mutableStateOf(true) }
    val trayState = rememberTrayState()
    val title = stringResource(Res.string.app_name)
    val icon = painterResource(Res.drawable.logo_vector)
    val alerts = koinInject<AlertsRepository>()
    val deals = koinInject<DealsRepository>()
    LaunchedEffect(trayState) {
        if (isTraySupported) {
            monitorDesktopAlerts(alerts, deals) { alert, price ->
                trayState.sendNotification(
                    Notification(
                        title = getString(Res.string.desktop_price_title, alert.gameTitle),
                        message = getString(Res.string.desktop_price_message, price.toString(), alert.targetPriceUsd),
                    ),
                )
            }
        }
    }
    if (isTraySupported) {
        Tray(state = trayState, icon = icon, tooltip = title, onAction = { visible = true }) {
            Item(stringResource(Res.string.desktop_open), onClick = { visible = true })
            Item(stringResource(Res.string.desktop_exit), onClick = onExit)
        }
    }
    Window(
        onCloseRequest = { if (isTraySupported) visible = false else onExit() },
        visible = visible,
        title = title,
        icon = icon,
        state = rememberWindowState(width = DesktopWindowTokens.width, height = DesktopWindowTokens.height),
    ) {
        App()
    }
}
