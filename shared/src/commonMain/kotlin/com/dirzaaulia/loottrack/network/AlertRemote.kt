package com.dirzaaulia.loottrack.network

import com.dirzaaulia.loottrack.auth.AuthUser
import com.dirzaaulia.loottrack.model.SavedAlert
import kotlinx.coroutines.flow.StateFlow

interface AlertRemote {
    val user: StateFlow<AuthUser?>
    suspend fun register(alert: SavedAlert): AuthUser?
    suspend fun delete(alert: SavedAlert): Boolean
}
