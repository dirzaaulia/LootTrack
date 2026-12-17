package com.dirzaaulia.loottrack.push

interface PushClient {
    val supported: Boolean
    suspend fun token(): String?
    suspend fun clear()
    suspend fun subscribeToTopic(topic: String): Boolean
    suspend fun unsubscribeFromTopic(topic: String): Boolean
}

internal class UnsupportedPushClient : PushClient {
    override val supported = false
    override suspend fun token(): String? = null
    override suspend fun clear() = Unit
    override suspend fun subscribeToTopic(topic: String): Boolean = false
    override suspend fun unsubscribeFromTopic(topic: String): Boolean = false
}

expect fun createPushClient(): PushClient
