package com.dirzaaulia.loottrack.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface OwnedAlertsDao {
    @Query("SELECT * FROM owned_alerts WHERE ownerUid = :uid ORDER BY createdAtTimestamp DESC")
    fun observe(uid: String): Flow<List<OwnedAlertEntity>>

    @Upsert
    suspend fun save(alert: OwnedAlertEntity)

    @Query("DELETE FROM owned_alerts WHERE ownerUid = :uid AND gameId = :gameId")
    suspend fun delete(uid: String, gameId: String)
}
