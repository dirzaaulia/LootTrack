package com.dirzaaulia.loottrack.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js

internal actual val supportsCustomUserAgent: Boolean = false

actual fun createHttpEngine(): HttpClientEngine = Js.create()
