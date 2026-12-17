@file:OptIn(ExperimentalWasmJsInterop::class)

package com.dirzaaulia.loottrack.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.js

@Composable
internal actual fun rememberSteamBrowser(): () -> SteamBrowser = remember {
    {
        val popup = steamPopup()
        object : SteamBrowser {
            override fun open(url: String) = popup.navigate(url)
            override fun close() = popup.close()
        }
    }
}

private external interface SteamPopup : JsAny {
    fun navigate(url: String)
    fun close()
}

private fun steamPopup(): SteamPopup = js(
    """{
        const popup = window.open("about:blank", "_blank", "popup,width=520,height=720");
        return {
            navigate(url) {
                if (!popup) throw new Error("Allow popups to sign in");
                popup.location.href = url;
            },
            close() { if (popup) popup.close(); }
        };
    }""",
)
