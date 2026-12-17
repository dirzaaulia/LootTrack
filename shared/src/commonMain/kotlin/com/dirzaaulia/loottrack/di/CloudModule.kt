package com.dirzaaulia.loottrack.di

import com.dirzaaulia.loottrack.auth.AuthRepository
import com.dirzaaulia.loottrack.auth.FirebaseAuthApi
import com.dirzaaulia.loottrack.auth.SteamLoginApi
import com.dirzaaulia.loottrack.auth.createAuthHttpEngine
import com.dirzaaulia.loottrack.auth.createAuthSessionStorage
import com.dirzaaulia.loottrack.network.AlertRemote
import com.dirzaaulia.loottrack.network.AuthenticatedAlertsApi
import com.dirzaaulia.loottrack.push.PushRepository
import com.dirzaaulia.loottrack.push.createPushClient
import com.dirzaaulia.loottrack.ui.account.AccountViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

val cloudModule = module {
    single(named("authEngine")) { createAuthHttpEngine() } onClose { it?.close() }
    single { createAuthSessionStorage(get()) }
    single { FirebaseAuthApi(get(named("authEngine"))) }
    single { SteamLoginApi(get(named("authEngine"))) }
    single { AuthRepository(get(), get()) }
    single { AuthenticatedAlertsApi(get(named("authEngine")), get()) }
    single<AlertRemote> { get<AuthenticatedAlertsApi>() }
    single { createPushClient() }
    single { PushRepository(get(), get(), get(), get()) }
    viewModel { AccountViewModel(get(), get()) }
}
