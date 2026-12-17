@file:OptIn(ExperimentalWasmJsInterop::class)

package com.dirzaaulia.loottrack.utils

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsException
import kotlinx.browser.window

actual fun openUrl(url: String) {
    try {
        window.open(url, "_blank", "noopener,noreferrer")
    } catch (_: JsException) {
        // Browser navigation restrictions leave the current page usable.
        return
    }
}
