package com.dirzaaulia.loottrack.auth

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.cio.CIO

actual fun createAuthHttpEngine(): HttpClientEngine = CIO.create()
