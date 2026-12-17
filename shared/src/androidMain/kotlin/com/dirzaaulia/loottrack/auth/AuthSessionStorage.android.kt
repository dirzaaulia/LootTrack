package com.dirzaaulia.loottrack.auth

import android.util.AtomicFile
import com.dirzaaulia.loottrack.data.getAndroidContext
import java.io.File
import java.io.FileNotFoundException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

actual fun createAuthSessionStorage(dispatcher: CoroutineDispatcher): AuthSessionStorage =
    AndroidAuthSessionStorage(dispatcher)

private class AndroidAuthSessionStorage(private val dispatcher: CoroutineDispatcher) : AuthSessionStorage {
    private val file: AtomicFile
        get() = AtomicFile(File(requireNotNull(getAndroidContext()).noBackupFilesDir, "auth-session"))

    override suspend fun read(): String? = withContext(dispatcher) {
        val bytes = try {
            file.readFully()
        } catch (_: FileNotFoundException) {
            return@withContext null
        }
        decryptSession(bytes).decodeToString()
    }

    override suspend fun write(value: String) = withContext(dispatcher) {
        val encrypted = encryptSession(value.encodeToByteArray())
        val target = file
        val output = target.startWrite()
        try {
            output.write(encrypted)
            target.finishWrite(output)
        } catch (error: java.io.IOException) {
            target.failWrite(output)
            throw error
        }
    }

    override suspend fun clear() = withContext(dispatcher) { file.delete() }
}
