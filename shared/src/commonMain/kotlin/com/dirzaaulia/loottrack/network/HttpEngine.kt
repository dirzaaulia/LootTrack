package com.dirzaaulia.loottrack.network

import io.ktor.client.engine.HttpClientEngine

internal const val LOOTTRACK_USER_AGENT = "LootTrack/1.0 (+https://lt.dirzaaulia.com)"

internal expect val supportsCustomUserAgent: Boolean

expect fun createHttpEngine(): HttpClientEngine
