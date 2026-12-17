package com.dirzaaulia.loottrack.auth

import io.ktor.client.engine.HttpClientEngine

// Keep credentials and bearer tokens out of the debug traffic inspector.
expect fun createAuthHttpEngine(): HttpClientEngine
