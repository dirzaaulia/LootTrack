package com.dirzaaulia.loottrack.push

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dirzaaulia.loottrack.auth.AuthRepository
import org.koin.core.context.GlobalContext

class PushTokenSyncWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val koin = GlobalContext.get()
        if (koin.get<AuthRepository>().initialize().isFailure) return Result.failure()
        val push = koin.get<PushRepository>()
        if (push.initialize().isFailure) return retryOrFail()
        return if (push.syncToken(inputData.getString("token")).isSuccess) Result.success() else retryOrFail()
    }

    private fun retryOrFail() = if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
}

private const val MAX_RETRIES = 3
