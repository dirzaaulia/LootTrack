package com.dirzaaulia.loottrack.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.dirzaaulia.loottrack.push.PushRepository
import org.koin.compose.koinInject

@Composable
internal fun CloudSessionEffects() {
    val auth = koinInject<AuthRepository>()
    val push = koinInject<PushRepository>()
    LaunchedEffect(auth, push) {
        auth.initialize()
        push.initialize()
        push.syncToken()
    }
}
