package com.dirzaaulia.loottrack.push

import android.app.NotificationManager
import com.dirzaaulia.loottrack.data.getAndroidContext
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

actual fun createPushClient(): PushClient = AndroidPushClient()

private class AndroidPushClient : PushClient {
    override val supported: Boolean
        get() = getAndroidContext()?.let { FirebaseApp.getApps(it).isNotEmpty() } == true

    override suspend fun token(): String? {
        if (!supported) return null
        val messaging = FirebaseMessaging.getInstance()
        messaging.isAutoInitEnabled = true
        return requireNotNull(withTimeoutOrNull(TOKEN_TIMEOUT_MILLIS) { messaging.token.await() })
    }

    override suspend fun clear() {
        getAndroidContext()?.getSystemService(NotificationManager::class.java)?.cancelAll()
        if (!supported) return
        val messaging = FirebaseMessaging.getInstance()
        messaging.isAutoInitEnabled = false
        check(
            withTimeoutOrNull(TOKEN_TIMEOUT_MILLIS) {
                messaging.deleteToken().await()
                true
            } == true,
        )
    }

    override suspend fun subscribeToTopic(topic: String): Boolean {
        if (!supported) return false
        return withTimeoutOrNull(TOKEN_TIMEOUT_MILLIS) {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            true
        } == true
    }

    override suspend fun unsubscribeFromTopic(topic: String): Boolean {
        if (!supported) return false
        return withTimeoutOrNull(TOKEN_TIMEOUT_MILLIS) {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
            true
        } == true
    }
}

private const val TOKEN_TIMEOUT_MILLIS = 15_000L
