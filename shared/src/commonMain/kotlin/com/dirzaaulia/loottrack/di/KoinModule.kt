package com.dirzaaulia.loottrack.di

import com.dirzaaulia.loottrack.data.AlertsRepository
import com.dirzaaulia.loottrack.data.DealsRepository
import com.dirzaaulia.loottrack.data.GiveawaysRepository
import com.dirzaaulia.loottrack.data.PriceHistoryRepository
import com.dirzaaulia.loottrack.data.SteamDeckRepository
import com.dirzaaulia.loottrack.data.SteamLibraryRepository
import com.dirzaaulia.loottrack.data.SteamWishlistRepository
import com.dirzaaulia.loottrack.domain.ConvertCurrencyUseCase
import com.dirzaaulia.loottrack.domain.CreatePriceAlertUseCase
import com.dirzaaulia.loottrack.domain.FilterCompliantContentUseCase
import com.dirzaaulia.loottrack.network.CurrencyApi
import com.dirzaaulia.loottrack.network.LootTrackApi
import com.dirzaaulia.loottrack.network.SteamApi
import com.dirzaaulia.loottrack.network.createHttpEngine
import com.dirzaaulia.loottrack.ui.alerts.PriceAlertViewModel
import com.dirzaaulia.loottrack.ui.detail.GameDetailViewModel
import com.dirzaaulia.loottrack.ui.giveaways.GiveawaysViewModel
import com.dirzaaulia.loottrack.ui.receipt.ReceiptViewModel
import com.dirzaaulia.loottrack.ui.receipt.createReceiptExporter
import com.dirzaaulia.loottrack.ui.wishlist.WishlistViewModel
import com.dirzaaulia.loottrack.viewmodel.DealsViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val appModule = module {
    single { createHttpEngine() }
    single { createReceiptExporter(get()) }
    viewModel { ReceiptViewModel(get()) }
    single { LootTrackApi(get()) }
    single { CurrencyApi(get()) }
    single { SteamApi(get()) }
    single { SteamDeckRepository(get(), get()) }
    single { SteamWishlistRepository(get(), get(), get(), get()) }
    single { SteamLibraryRepository(get(), get(), get()) }
    viewModel { WishlistViewModel(get(), get(), get()) }
    single { GiveawaysRepository(get(), get(), get()) }
    viewModel { GiveawaysViewModel(get(), get()) }
    single { PriceHistoryRepository(get(), get()) }
    viewModel { GameDetailViewModel(get(), get(), get(), get()) }
    single { DealsRepository(get(), get(), get(), get()) }
    single { AlertsRepository(get(), get(), get(), get()) }
    factory { ConvertCurrencyUseCase() }
    factory { CreatePriceAlertUseCase(get()) }
    viewModel { PriceAlertViewModel(get(), get(), get()) }
    factory { FilterCompliantContentUseCase() }
    viewModel { DealsViewModel(get(), get(), get(), get(), get(), get()) }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(appModule, storageModule, cloudModule)
}
