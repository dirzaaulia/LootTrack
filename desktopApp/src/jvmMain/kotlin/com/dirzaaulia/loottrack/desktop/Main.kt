package com.dirzaaulia.loottrack.desktop

import androidx.compose.ui.window.application
import com.dirzaaulia.loottrack.di.initKoin
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.ui.desktop.LootTrackDesktopWindow
import org.koin.core.context.stopKoin

fun main() {
    initKoin()
    isAdsDisabledGlobal = true
    application {
        LootTrackDesktopWindow {
            stopKoin()
            exitApplication()
        }
    }
}
