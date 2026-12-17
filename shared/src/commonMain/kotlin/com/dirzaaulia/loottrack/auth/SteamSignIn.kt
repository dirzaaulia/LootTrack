package com.dirzaaulia.loottrack.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.koin.compose.koinInject

data class SteamCredential(val steamId: String, val customToken: String)

internal interface SteamBrowser {
    fun open(url: String)
    fun close()
}

@Composable
internal expect fun rememberSteamBrowser(): () -> SteamBrowser

@Composable
internal fun rememberSteamSignIn(): () -> (suspend () -> SteamCredential) {
    val api = koinInject<SteamLoginApi>()
    val browser = rememberSteamBrowser()
    return remember(api, browser) {
        {
            val session = browser()
            suspend {
                try {
                    api.signIn(session::open)
                } finally {
                    session.close()
                }
            }
        }
    }
}
