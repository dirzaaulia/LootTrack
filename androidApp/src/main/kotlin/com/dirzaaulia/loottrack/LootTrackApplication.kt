package com.dirzaaulia.loottrack

import android.app.Application
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.dirzaaulia.loottrack.data.initAndroidContext
import com.dirzaaulia.loottrack.di.initKoin
import com.dirzaaulia.loottrack.utils.initUrlLauncherContext
import org.koin.core.context.GlobalContext

class LootTrackApplication :
    Application(),
    Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()

    override fun onCreate() {
        super.onCreate()
        initAndroidContext(this)
        initUrlLauncherContext(this)
        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context)
                .components {
                    add(KtorNetworkFetcherFactory())
                }
                .crossfade(true)
                .build()
        }
        if (GlobalContext.getOrNull() == null) initKoin()
    }
}
