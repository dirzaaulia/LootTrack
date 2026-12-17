package com.dirzaaulia.loottrack.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dirzaaulia.loottrack.data.GiveawaysRepository
import org.koin.core.context.GlobalContext

class FreeGameRefreshWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val refreshed = GlobalContext.get().get<GiveawaysRepository>().refresh()
        FreeGameWidget().updateAll(applicationContext)
        return when {
            refreshed.isSuccess -> Result.success()
            runAttemptCount < FreeGameWidgetTokens.MAXIMUM_RETRIES -> Result.retry()
            else -> Result.failure()
        }
    }
}

internal fun enqueueWidgetRefresh(context: Context) {
    val request = OneTimeWorkRequestBuilder<FreeGameRefreshWorker>()
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .build()
    WorkManager.getInstance(context).enqueueUniqueWork(
        "loottrack-free-game-widget",
        ExistingWorkPolicy.KEEP,
        request,
    )
}
