package com.example.ads

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * Clean, safe, memory-conscious AdMob Banner View for Jetpack Compose.
 * Creates a fresh View in factory (avoiding parent reuse crashes) while
 * pausing/resuming WebView rendering with the host lifecycle to keep
 * background memory usage minimal.
 */
@Composable
fun AdBannerView(
    modifier: Modifier = Modifier
) {
    val canShowAds by AdConfig.canShowAdsFlow.collectAsState()
    if (!AdConfig.isAdsEnabled || !canShowAds || AdConfig.isEmulator()) return

    val lifecycleOwner = LocalLifecycleOwner.current
    var activeAdView by remember { mutableStateOf<AdView?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    try {
                        activeAdView?.resume()
                    } catch (_: Throwable) {
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        activeAdView?.pause()
                    } catch (_: Throwable) {
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ad_banner_container")
            .navigationBarsPadding()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admob_banner_view"),
            factory = { context ->
                try {
                    AdView(context).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = AdConfig.getBannerAdUnitId()
                        adListener = object : AdListener() {
                            override fun onAdFailedToLoad(error: LoadAdError) {
                                // Silent safe handling on network/ad inventory absence
                            }
                        }
                        loadAd(AdRequest.Builder().build())
                    }.also { created ->
                        activeAdView = created
                    }
                } catch (_: Throwable) {
                    // Safe blank placeholder if WebView or Google Play Services is missing
                    View(context)
                }
            },
            onRelease = { view ->
                try {
                    if (activeAdView === view) {
                        activeAdView = null
                    }
                    (view as? AdView)?.apply {
                        pause()
                        destroy()
                    }
                } catch (_: Throwable) {
                }
            }
        )
    }
}
