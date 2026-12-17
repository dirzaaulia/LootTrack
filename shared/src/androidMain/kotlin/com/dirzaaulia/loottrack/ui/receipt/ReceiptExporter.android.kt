package com.dirzaaulia.loottrack.ui.receipt

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import com.dirzaaulia.loottrack.data.getAndroidContext
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal actual fun createReceiptExporter(dispatcher: CoroutineDispatcher) = ReceiptExporter { bitmap, title, link ->
    val context = requireNotNull(getAndroidContext())
    val file = withContext(dispatcher) {
        val directory = File(context.cacheDir, "receipts")
        check(directory.isDirectory || directory.mkdirs())
        directory.listFiles()?.filter { it.lastModified() < System.currentTimeMillis() - RECEIPT_RETENTION_MILLIS }
            ?.forEach { it.delete() }
        File.createTempFile("loottrack-", ".png", directory).also { target ->
            target.outputStream().use { stream ->
                check(bitmap.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, stream))
            }
        }
    }
    currentCoroutineContext().ensureActive()
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.receipts", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, link)
        clipData = ClipData.newUri(context.contentResolver, title, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
}

private const val PNG_QUALITY = 100
private const val RECEIPT_RETENTION_MILLIS = 24 * 60 * 60 * 1_000L
