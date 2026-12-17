package com.dirzaaulia.loottrack.auth

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

actual fun createAuthHttpEngine(): HttpClientEngine = OkHttp.create()
