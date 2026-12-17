package com.dirzaaulia.loottrack.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.dirzaaulia.loottrack.utils.openUrl

@Composable
internal actual fun rememberSteamBrowser(): () -> SteamBrowser = remember {
    {
        object : SteamBrowser {
            override fun open(url: String) = openUrl(url)
            override fun close() = Unit
        }
    }
}
