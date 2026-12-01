package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ads.AdConfig
import com.example.ads.ConsentManager
import com.example.ui.TruthPopApp
import com.example.ui.TruthPopViewModel
import com.example.ui.theme.TruthPopTheme
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {

    private val viewModel: TruthPopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
        } catch (_: Throwable) {
            // Graceful fallback on older OEM system bar controllers
        }

        // Gather UMP consent first; Mobile Ads only initializes with clearance.
        // The game stays 100% playable even if ads never initialize.
        try {
            ConsentManager.gatherConsent(this) { canRequestAds ->
                if (!canRequestAds || AdConfig.isEmulator()) return@gatherConsent
                try {
                    val requestConfig = com.google.android.gms.ads.RequestConfiguration.Builder()
                        .setTestDeviceIds(listOf(com.google.android.gms.ads.AdRequest.DEVICE_ID_EMULATOR))
                        .build()
                    MobileAds.setRequestConfiguration(requestConfig)

                    MobileAds.initialize(this@MainActivity) {
                        try {
                            AdConfig.setCanShowAds(true)
                        } catch (_: Throwable) {
                        }
                    }
                } catch (_: Throwable) {
                    // Keep app 100% playable even if Google Play Services is absent
                }
            }
        } catch (_: Throwable) {
            // Keep app 100% playable even if consent services are absent
        }

        setContent {
            TruthPopTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TruthPopApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_UI_HIDDEN) {
            com.example.ads.InterstitialAdManager.release()
        }
    }
}
