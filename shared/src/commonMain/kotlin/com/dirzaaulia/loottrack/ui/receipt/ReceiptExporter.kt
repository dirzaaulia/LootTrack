package com.dirzaaulia.loottrack.ui.receipt

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.CoroutineDispatcher

internal fun interface ReceiptExporter {
    suspend fun export(bitmap: ImageBitmap, title: String, link: String): Boolean
}

internal expect fun createReceiptExporter(dispatcher: CoroutineDispatcher): ReceiptExporter
