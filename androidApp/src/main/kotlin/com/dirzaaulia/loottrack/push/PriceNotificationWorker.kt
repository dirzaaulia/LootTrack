package com.dirzaaulia.loottrack.push

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.context.GlobalContext

class PriceNotificationWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val message = mapOf(
            "kind" to "price_drop",
            "uid" to inputData.getString("uid").orEmpty(),
            "eventId" to inputData.getString("eventId").orEmpty(),
            "title" to inputData.getString("title").orEmpty(),
            "priceUsd" to inputData.getString("priceUsd").orEmpty(),
            "dealId" to inputData.getString("dealId").orEmpty(),
        ).toPricePushMessage() ?: return Result.failure()
        GlobalContext.get().get<PushRepository>().deliverIfAllowed(message.uid) {
            showPriceNotification(applicationContext, message)
        }
        return Result.success()
    }
}
