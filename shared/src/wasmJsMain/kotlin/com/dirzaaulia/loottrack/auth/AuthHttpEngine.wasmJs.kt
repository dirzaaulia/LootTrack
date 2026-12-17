package com.dirzaaulia.loottrack.auth

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js

actual fun createAuthHttpEngine(): HttpClientEngine = Js.create()
