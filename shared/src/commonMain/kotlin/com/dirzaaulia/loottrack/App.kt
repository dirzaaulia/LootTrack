package com.dirzaaulia.loottrack

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.map.Mapper
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.dirzaaulia.loottrack.auth.CloudSessionEffects
import com.dirzaaulia.loottrack.network.resolvePlatformImageUrl
import com.dirzaaulia.loottrack.theme.LootTrackTheme
import com.dirzaaulia.loottrack.ui.deals.DealsScreen
import com.dirzaaulia.loottrack.ui.splash.SplashScreen
import com.dirzaaulia.loottrack.utils.isComposeSplashEnabled
import com.dirzaaulia.loottrack.viewmodel.DealsViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(
    modifier: Modifier = Modifier,
    viewModel: DealsViewModel = koinViewModel(),
    openGiveaways: Boolean = false,
    onConsumeGiveaways: () -> Unit = {},
) {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(
                    Mapper<String, String> { data, _ ->
                        resolvePlatformImageUrl(data).takeIf { it != data }
                    },
                )
                add(KtorNetworkFetcherFactory())
            }
            .crossfade(true)
            .build()
    }
    CloudSessionEffects()
    var isDarkTheme by remember { mutableStateOf(true) }
    var showSplash by remember { mutableStateOf(isComposeSplashEnabled()) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LootTrackTheme(darkTheme = isDarkTheme) {
        Surface(modifier.fillMaxSize()) {
            if (showSplash) {
                SplashScreen(
                    isDataReady = !uiState.isLoading,
                    onFinish = { showSplash = false },
                )
            } else {
                DealsScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme },
                    openGiveaways = openGiveaways,
                    onConsumeGiveaways = onConsumeGiveaways,
                )
            }
        }
    }
}
