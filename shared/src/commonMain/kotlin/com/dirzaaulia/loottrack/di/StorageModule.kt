package com.dirzaaulia.loottrack.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.dirzaaulia.loottrack.data.LegacyPreferenceStorage
import com.dirzaaulia.loottrack.data.LegacyPreferencesMigration
import com.dirzaaulia.loottrack.data.PreferenceStorage
import com.dirzaaulia.loottrack.data.local.LootTrackDatabase
import com.dirzaaulia.loottrack.data.local.RoomPreferencesStorage
import com.dirzaaulia.loottrack.data.local.createLootTrackDatabase
import com.dirzaaulia.loottrack.data.local.storageDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

val storageModule = module {
    single<CoroutineDispatcher> { storageDispatcher() }
    single { createLootTrackDatabase(get()) } onClose { it?.close() }
    single { get<LootTrackDatabase>().dao() }
    single { get<LootTrackDatabase>().steamDao() }
    single { get<LootTrackDatabase>().ownedAlertsDao() }
    single { LegacyPreferenceStorage() }
    single(named("preferencesScope")) {
        CoroutineScope(SupervisorJob() + get<CoroutineDispatcher>())
    } onClose { it?.cancel() }
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create(
            storage = RoomPreferencesStorage(get()),
            migrations = listOf(LegacyPreferencesMigration(get())),
            scope = get(named("preferencesScope")),
        )
    }
    single { PreferenceStorage(get()) }
}
