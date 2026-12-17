@file:OptIn(ExperimentalWasmJsInterop::class)

package com.dirzaaulia.loottrack.ui.receipt

import androidx.compose.ui.graphics.asSkiaBitmap
import kotlin.io.encoding.Base64
import kotlin.js.ExperimentalWasmJsInterop
import kotlinx.browser.document
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import org.w3c.dom.HTMLAnchorElement

internal actual fun createReceiptExporter(dispatcher: CoroutineDispatcher) = ReceiptExporter { bitmap, _, _ ->
    val encoded = withContext(dispatcher) {
        val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
        try {
            val data = requireNotNull(image.encodeToData())
            try {
                Base64.encode(data.bytes)
            } finally {
                data.close()
            }
        } finally {
            image.close()
        }
    }
    val anchor = document.createElement("a") as HTMLAnchorElement
    anchor.href = "data:image/png;base64,$encoded"
    anchor.download = "loottrack-receipt.png"
    try {
        document.body?.appendChild(anchor)
        anchor.click()
    } finally {
        anchor.remove()
    }
    true
}
