package com.dirzaaulia.loottrack.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.dirzaaulia.loottrack.R

internal fun showPriceNotification(context: Context, message: PricePushMessage) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
        NotificationChannel(
            PRICE_CHANNEL,
            context.getString(R.string.push_price_channel),
            NotificationManager.IMPORTANCE_DEFAULT,
        ),
    )
    val claim = Uri.Builder().scheme("https").authority("lt.dirzaaulia.com")
        .appendPath("go")
        .appendPath(message.dealId).build()
    val pending = PendingIntent.getActivity(
        context,
        0,
        Intent(Intent.ACTION_VIEW, claim),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val notification = NotificationCompat.Builder(context, PRICE_CHANNEL)
        .setSmallIcon(R.drawable.ic_free_games)
        .setContentTitle(context.getString(R.string.push_price_title, message.title))
        .setContentText(context.getString(R.string.push_price_body, message.priceUsd))
        .setContentIntent(pending).setAutoCancel(true).build()
    NotificationManagerCompat.from(context).notify(message.eventId, 0, notification)
}

private const val PRICE_CHANNEL = "loottrack-price-alerts"
