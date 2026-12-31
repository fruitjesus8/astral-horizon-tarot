package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.TwilightDeep
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

sealed interface RewardedAdStatus {
    data object Idle : RewardedAdStatus
    data object Loading : RewardedAdStatus
    data object Ready : RewardedAdStatus
    data object Showing : RewardedAdStatus
    data class Failed(val message: String) : RewardedAdStatus
}

object AdMobManager {
    private const val TAG = "AdMobManager"

    const val APP_ID = "ca-app-pub-2694156032976621~4805590066"
    const val BANNER_AD_UNIT_ID = "ca-app-pub-2694156032976621/6220054567"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-2694156032976621/4455546754"

    private val mainHandler = Handler(Looper.getMainLooper())
    private val initStarted = AtomicBoolean(false)
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _rewardedStatus = MutableStateFlow<RewardedAdStatus>(RewardedAdStatus.Idle)
    val rewardedStatus: StateFlow<RewardedAdStatus> = _rewardedStatus.asStateFlow()

    private var cachedRewardedAd: RewardedAd? = null
    private var cachedRewardedUnitId: String? = null
    private var isRewardedLoading = false

    /**
     * Must be invoked on a background thread (e.g., Dispatchers.IO).
     */
    fun initializeOnBackground(context: Context) {
        if (!initStarted.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        try {
            MobileAds.initialize(appContext) {
                Log.d(TAG, "Google Mobile Ads SDK initialized.")
                _isInitialized.value = true
                preloadRewardedAd(appContext, REWARDED_AD_UNIT_ID)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Google Mobile Ads SDK", e)
            initStarted.set(false)
        }
    }

    fun preloadRewardedAd(
        context: Context,
        adUnitId: String = REWARDED_AD_UNIT_ID,
        forceReload: Boolean = false
    ) {
        val appContext = context.applicationContext
        mainHandler.post {
            if (!_isInitialized.value) return@post
            if (!forceReload && cachedRewardedAd != null && cachedRewardedUnitId == adUnitId) {
                _rewardedStatus.value = RewardedAdStatus.Ready
                return@post
            }
            if (isRewardedLoading && cachedRewardedUnitId == adUnitId) {
                return@post
            }

            isRewardedLoading = true
            cachedRewardedUnitId = adUnitId
            _rewardedStatus.value = RewardedAdStatus.Loading

            RewardedAd.load(
                appContext,
                adUnitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        Log.d(TAG, "Rewarded video ad loaded.")
                        isRewardedLoading = false
                        cachedRewardedAd = ad
                        cachedRewardedUnitId = adUnitId
                        _rewardedStatus.value = RewardedAdStatus.Ready
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.w(TAG, "Rewarded video failed to load (${adError.code}): ${adError.message}")
                        isRewardedLoading = false
                        cachedRewardedAd = null
                        _rewardedStatus.value = RewardedAdStatus.Failed(
                            message = adError.message.ifBlank { "No video ad available right now." }
                        )
                    }
                }
            )
        }
    }

    fun showRewardedAd(
        activity: Activity,
        adUnitId: String = REWARDED_AD_UNIT_ID,
        onRewardEarned: () -> Unit,
        onDismissed: (earnedReward: Boolean) -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        val ad = cachedRewardedAd
        if (ad == null || cachedRewardedUnitId != adUnitId) {
            preloadRewardedAd(activity.applicationContext, adUnitId, forceReload = true)
            onUnavailable("Video ad is still loading. Please try again in a moment.")
            return
        }

        // Consume single-use RewardedAd instance before showing
        cachedRewardedAd = null
        var earnedReward = false
        _rewardedStatus.value = RewardedAdStatus.Showing

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "Rewarded video ad showing full screen.")
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Rewarded video failed to show (${adError.code}): ${adError.message}")
                _rewardedStatus.value = RewardedAdStatus.Failed(
                    message = adError.message.ifBlank { "Unable to display the video ad right now." }
                )
                preloadRewardedAd(activity.applicationContext, adUnitId, forceReload = true)
                onUnavailable(adError.message.ifBlank { "Unable to display the video ad right now." })
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Rewarded video dismissed. earnedReward=$earnedReward")
                _rewardedStatus.value = RewardedAdStatus.Idle
                onDismissed(earnedReward)
                preloadRewardedAd(activity.applicationContext, adUnitId, forceReload = true)
            }
        }

        ad.show(activity) { rewardItem ->
            Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
            earnedReward = true
            onRewardEarned()
        }
    }
}

@Composable
fun AnchoredAdaptiveBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobManager.BANNER_AD_UNIT_ID,
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: (LoadAdError) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isSdkReady by AdMobManager.isInitialized.collectAsStateWithLifecycle()
    val currentOnLoaded by rememberUpdatedState(onAdLoaded)
    val currentOnFailed by rememberUpdatedState(onAdFailedToLoad)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(TwilightDeep.copy(alpha = 0.96f))
            .testTag("admob_banner_container"),
        contentAlignment = Alignment.Center
    ) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val adSize = remember(widthDp, context) {
            AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, widthDp)
        }

        val adView = remember(adUnitId, adSize) {
            AdView(context).apply {
                this.adUnitId = adUnitId
                setAdSize(adSize)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        currentOnLoaded()
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.w("AdMobBanner", "Banner failed to load (${adError.code}): ${adError.message}")
                        currentOnFailed(adError)
                    }
                }
            }
        }

        LaunchedEffect(adView, isSdkReady) {
            if (isSdkReady) {
                adView.loadAd(AdRequest.Builder().build())
            }
        }

        DisposableEffect(adView, lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> adView.resume()
                    Lifecycle.Event.ON_PAUSE -> adView.pause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                adView.destroy()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { adView },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
