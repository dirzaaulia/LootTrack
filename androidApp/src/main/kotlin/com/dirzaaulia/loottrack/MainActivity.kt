package com.dirzaaulia.loottrack

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.dirzaaulia.loottrack.ui.components.NativeAdPreloader
import com.dirzaaulia.loottrack.ui.components.initializeLootTrackAds
import com.dirzaaulia.loottrack.ui.components.isAdsDisabledGlobal
import com.dirzaaulia.loottrack.widget.OPEN_GIVEAWAYS
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class MainActivity : ComponentActivity() {
    private var openGiveaways by mutableStateOf(false)
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* No action required. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        openGiveaways = savedInstanceState?.getBoolean(OPEN_GIVEAWAYS)
            ?: (intent?.getBooleanExtra(OPEN_GIVEAWAYS, false) == true)
        configureAdVisibility(intent)
        initializeAds()
        checkAndRequestNotificationPermission()
        setContent {
            App(openGiveaways = openGiveaways, onConsumeGiveaways = { openGiveaways = false })
        }
    }

    private fun initializeAds() {
        if (isAdsDisabledGlobal) return
        val dispatcher = GlobalContext.get().get<CoroutineDispatcher>()
        lifecycleScope.launch { initializeLootTrackAds(applicationContext, dispatcher) }
    }

    private fun configureAdVisibility(incoming: Intent?) {
        val requested = incoming?.getBooleanExtra("hide_ads", false) == true ||
            incoming?.getBooleanExtra("demo_mode", false) == true
        if (requested || systemDemoEnabled()) {
            isAdsDisabledGlobal = true
            NativeAdPreloader.clear()
        }
    }

    private fun systemDemoEnabled(): Boolean = try {
        Settings.Global.getInt(contentResolver, "sysui_demo_allowed", 0) == 1 &&
            Settings.Global.getString(contentResolver, "sysui_tuner_demo_on") == "1"
    } catch (_: SecurityException) {
        false
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(OPEN_GIVEAWAYS, openGiveaways)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) NativeAdPreloader.clear()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        configureAdVisibility(intent)
        openGiveaways = intent.getBooleanExtra(OPEN_GIVEAWAYS, false)
    }
}

@Preview
@Composable
private fun AppAndroidPreview() {
    App()
}
