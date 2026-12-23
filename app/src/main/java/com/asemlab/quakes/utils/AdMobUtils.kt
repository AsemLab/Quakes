package com.asemlab.quakes.utils

import android.app.Activity
import android.content.Context
import com.asemlab.quakes.BuildConfig
import com.blankj.utilcode.util.LogUtils
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdPreloader
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd as SdkBannerAd

object AdMobUtils {

    private const val TAG = "AdMobUtils"

    private var canShowAppOpenAd = true
    private var isShowingAppOpenAd = false
    private lateinit var consentInformation: ConsentInformation

    fun initialize(activity: Activity) {
        val initConfig = InitializationConfig.Builder(BuildConfig.APPLICATION_ADMOB_ID).build()
        MobileAds.initialize(activity, initConfig) {
            startInterstitialPreloading(BuildConfig.INTERSTITIAL_ID)
            startAppOpenPreloading(BuildConfig.APP_OPEN_ID)
            MobileAds.setUserMutedApp(true)
//            LogUtils.d(TAG, it.totalLatency)
        }
    }

    fun getBannerAd(context: Context): AdView? {
        if (!canRequestAds()) return null

        return AdView(context).apply { loadBannerAd(this) }
    }

    private fun loadBannerAd(adView: AdView) {
        val request = BannerAdRequest.Builder(BuildConfig.BANNER_ID, AdSize.BANNER).build()
        // The SDK registers the loaded banner on this same view, including refreshed ads.
        adView.loadAd(request, object : AdLoadCallback<SdkBannerAd> {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                LogUtils.w(TAG, "Banner Ad failed to load", adError.message)
            }

            override fun onAdLoaded(ad: SdkBannerAd) {
                LogUtils.d(TAG, "Banner Ad loaded")
            }
        })
    }

    fun startInterstitialPreloading(adUnitId: String) {
        val adRequest = AdRequest.Builder(adUnitId).build()
        val preloadConfig = PreloadConfiguration(adRequest, bufferSize = 2)
        InterstitialAdPreloader.start(adUnitId, preloadConfig)
    }

    fun pollAndShowInterstitialAd(activity: Activity, adUnitId: String) {
        if (!canRequestAds()) return
        val ad = InterstitialAdPreloader.pollAd(adUnitId)
        if (ad == null) {
            LogUtils.e(TAG, "Interstitial Ad is not available.")
            return
        }

        LogUtils.d(TAG, "Interstitial Ad response info: ${ad.getResponseInfo()}")

        ad.adEventCallback =
            object : InterstitialAdEventCallback {
                override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                    super.onAdFailedToShowFullScreenContent(fullScreenContentError)
                    LogUtils.d(TAG, "Interstitial Ad failed to show fullscreen content.")
                }

                override fun onAdShowedFullScreenContent() {
                    super.onAdShowedFullScreenContent()
                    LogUtils.d(TAG, "Interstitial Ad showed fullscreen content.")
                }

                override fun onAdImpression() {
                    LogUtils.d(TAG, "Interstitial Ad recorded an impression.")
                }
            }
        ad.show(activity)
    }

    fun startAppOpenPreloading(adUnitId: String) {
        val adRequest = AdRequest.Builder(adUnitId).build()
        val preloadConfig = PreloadConfiguration(adRequest, bufferSize = 5)
        AppOpenAdPreloader.start(adUnitId, preloadConfig)
    }

    fun pollAndShowAppOpenAd(activity: Activity, adUnitId: String) {
        if (isShowingAppOpenAd || !canShowAppOpenAd || activity.isFinishing ||
            activity.isDestroyed || !canRequestAds()
        )
            return

        val ad = AppOpenAdPreloader.pollAd(adUnitId)
        if (ad == null) {
            LogUtils.e(TAG, "App Open Ad is not available.")
            return
        }

        LogUtils.d(TAG, "App Open ad response info: ${ad.getResponseInfo()}")

        ad.adEventCallback =
            object : AppOpenAdEventCallback {
                override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                    super.onAdFailedToShowFullScreenContent(fullScreenContentError)
                    LogUtils.d(TAG, "App Open Ad failed to show fullscreen content.")
                    isShowingAppOpenAd = false
                    setShowAppOpen(false)
                }

                override fun onAdShowedFullScreenContent() {
                    super.onAdShowedFullScreenContent()
                    LogUtils.d(TAG, "App Open Ad showed fullscreen content.")
                    setShowAppOpen(false)
                }

                override fun onAdImpression() {
                    super.onAdImpression()
                    LogUtils.d(TAG, "App Open ad recorded an impression.")
                }

                override fun onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent()
                    LogUtils.d(TAG, "App Open ad dismissed fullscreen content.")
                    isShowingAppOpenAd = false
                    setShowAppOpen(false)
                }
            }
        // Reserve the presentation before show() can trigger another activity resume.
        isShowingAppOpenAd = true
        setShowAppOpen(false)
        ad.show(activity)
    }

    fun setShowAppOpen(value: Boolean) {
        canShowAppOpenAd = value
    }

    fun requestAdsConsent(activity: Activity) {
        val debugSettings = ConsentDebugSettings
            .Builder(activity)
            .setForceTesting(true)
            .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
            .addTestDeviceHashedId("93B17F461DAB05F60553D360A4810EF4") // J3
            .addTestDeviceHashedId("B6B778DF986275986E11EFA670EA02E0") // M32
            .build()

        val params = ConsentRequestParameters
            .Builder()
            .setConsentDebugSettings(debugSettings)
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInformation = UserMessagingPlatform.getConsentInformation(activity)
        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                try {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        activity
                    ) { loadAndShowError ->
                        // Consent gathering failed.
                        loadAndShowError?.let {
                            LogUtils.w(
                                TAG,
                                String.format(
                                    "%s: %s",
                                    loadAndShowError.errorCode,
                                    loadAndShowError.message
                                )
                            )

                        }

                        // Consent has been gathered.
                        if (consentInformation.canRequestAds()) {
                            initialize(activity)
                        }
                    }
                } catch (e: Exception) {
                    LogUtils.e(TAG, "${e.message}")
                }
            },
            { requestConsentError ->
                // Consent gathering failed.
                LogUtils.e(
                    TAG,
                    String.format(
                        "%s: %s",
                        requestConsentError.errorCode,
                        requestConsentError.message
                    )
                )
            })

        if (consentInformation.canRequestAds()) {
            initialize(activity)
        }
    }

    fun canRequestAds() = consentInformation.canRequestAds()
}
