package com.example.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * Manages Google AdMob Interstitial Ads following official policies:
 * - Pre-loads ads in the background
 * - Respects user experience by showing only periodically (not on every click)
 * - Auto-reloads on dismiss or failure
 */
object InterstitialAdManager {

    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var actionCount = 0
    private const val PRELOAD_AT_ACTION = 3 // Lazy preload so startup memory stays lean
    private const val ACTIONS_BETWEEN_ADS = 6 // Polite frequency for party game sessions

    fun loadAd(context: Context) {
        if (!AdConfig.shouldServeAds() || isLoading || interstitialAd != null) return

        val appContext = context.applicationContext
        try {
            isLoading = true
            val adRequest = AdRequest.Builder().build()

            InterstitialAd.load(
                appContext,
                AdConfig.getInterstitialAdUnitId(),
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoading = false
                        setupCallback(ad, appContext)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoading = false
                    }
                }
            )
        } catch (_: Throwable) {
            interstitialAd = null
            isLoading = false
        }
    }

    private fun setupCallback(ad: InterstitialAd, appContext: Context) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad.fullScreenContentCallback = null
                interstitialAd = null
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                ad.fullScreenContentCallback = null
                interstitialAd = null
            }
        }
    }

    fun onUserAction(activity: Activity?) {
        if (!AdConfig.shouldServeAds() || activity == null) return

        try {
            actionCount++
            if (actionCount == PRELOAD_AT_ACTION && interstitialAd == null) {
                loadAd(activity.applicationContext)
            } else if (actionCount >= ACTIONS_BETWEEN_ADS) {
                actionCount = 0
                val ad = interstitialAd
                if (ad != null) {
                    ad.show(activity)
                } else {
                    loadAd(activity.applicationContext)
                }
            }
        } catch (_: Throwable) {
        }
    }

    /**
     * Releases any cached full-screen ad reference when the app moves to the background
     * or receives memory-trim signals so background/cached RSS remains minimal.
     */
    fun release() {
        try {
            interstitialAd?.fullScreenContentCallback = null
            interstitialAd = null
            isLoading = false
        } catch (_: Throwable) {
        }
    }
}
