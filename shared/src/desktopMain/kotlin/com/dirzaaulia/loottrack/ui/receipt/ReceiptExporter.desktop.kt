package com.dirzaaulia.loottrack.ui.receipt

import androidx.compose.ui.graphics.asSkiaBitmap
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

internal actual fun createReceiptExporter(dispatcher: CoroutineDispatcher) = ReceiptExporter { bitmap, title, _ ->
    val dialog = FileDialog(null as Frame?, title, FileDialog.SAVE)
    val target = try {
        dialog.file = "loottrack-receipt.png"
        dialog.isVisible = true
        dialog.file?.let { File(dialog.directory, it) }
    } finally {
        dialog.dispose()
    }
    currentCoroutineContext().ensureActive()
    if (target == null) {
        false
    } else {
        withContext(dispatcher) {
            Image.makeFromBitmap(bitmap.asSkiaBitmap()).use { image ->
                requireNotNull(image.encodeToData()).use { data -> target.writeBytes(data.bytes) }
            }
        }
        true
    }
}
