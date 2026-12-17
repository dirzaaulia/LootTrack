package com.dirzaaulia.loottrack.push

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class LootTrackMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        if (token.isBlank()) return
        val request = OneTimeWorkRequestBuilder<PushTokenSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setInputData(workDataOf("token" to token))
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork("push-token-sync", ExistingWorkPolicy.REPLACE, request)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val price = message.data.toPricePushMessage() ?: return
        val work = OneTimeWorkRequestBuilder<PriceNotificationWorker>()
            .setInputData(
                workDataOf(
                    "uid" to price.uid,
                    "eventId" to price.eventId,
                    "title" to price.title,
                    "priceUsd" to price.priceUsd,
                    "dealId" to price.dealId,
                ),
            )
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "price-notification-${price.eventId}",
            ExistingWorkPolicy.KEEP,
            work,
        )
    }
}
