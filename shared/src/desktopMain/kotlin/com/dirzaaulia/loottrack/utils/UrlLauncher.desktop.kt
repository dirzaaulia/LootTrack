package com.dirzaaulia.loottrack.utils

import java.awt.Desktop
import java.net.URI

actual fun openUrl(url: String) {
    try {
        val uri = URI(url)
        if (uri.scheme !in setOf("https", "http") || uri.host.isNullOrBlank()) return
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(uri)
        }
    } catch (_: Exception) {
        System.err.println("LootTrack could not open the system browser")
    }
}
