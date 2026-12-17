package com.dirzaaulia.loottrack.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO

internal actual val supportsCustomUserAgent: Boolean = true

actual fun createHttpEngine(): HttpClientEngine = CIO.create()
