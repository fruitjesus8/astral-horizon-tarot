package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.ChampagneHairline
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.MutedMoonGray
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SmokedIndigo
import com.example.ui.theme.TwilightMidnight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardedAdWallSheet(
    totalAdsRequired: Int = 1,
    adUnitId: String = AdMobManager.REWARDED_AD_UNIT_ID,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isSdkReady by AdMobManager.isInitialized.collectAsStateWithLifecycle()
    val rewardedStatus by AdMobManager.rewardedStatus.collectAsStateWithLifecycle()

    var adsCompleted by remember { mutableIntStateOf(0) }
    var isShowingVideo by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val allDone = adsCompleted >= totalAdsRequired
    val isSingleAd = totalAdsRequired == 1
    val isLoading = rewardedStatus is RewardedAdStatus.Loading || (!isSdkReady && !allDone)
    val isReady = rewardedStatus is RewardedAdStatus.Ready
    val loadError = (rewardedStatus as? RewardedAdStatus.Failed)?.message

    LaunchedEffect(isSdkReady, adUnitId, allDone) {
        if (isSdkReady && !allDone) {
            AdMobManager.preloadRewardedAd(context, adUnitId)
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isShowingVideo) onDismiss() },
        sheetState = sheetState,
        containerColor = SmokedIndigo,
        contentColor = AlabasterStarlight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (allDone) AuroraMint.copy(alpha = 0.16f) else ChampagnePearl.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (allDone) AuroraMint.copy(alpha = 0.5f) else ChampagneHairline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (allDone) Icons.Rounded.CheckCircle else Icons.Rounded.SlowMotionVideo,
                        contentDescription = null,
                        tint = if (allDone) AuroraMint else ChampagnePearl,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (allDone) {
                            if (isSingleAd) "ONE CARD UNLOCKED" else "ONE CARD UNLOCKED ($adsCompleted/$totalAdsRequired ADS)"
                        } else {
                            if (isSingleAd) "FREE UNLOCK • 1 REWARDED VIDEO" else "FREE UNLOCK • $adsCompleted OF $totalAdsRequired VIDEOS WATCHED"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (allDone) AuroraMint else ChampagnePearl
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = when {
                    allDone -> "Your Daily Card Is Ready"
                    isShowingVideo -> "Playing Rewarded Video"
                    else -> "Unlock One Card Spread Free"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = AlabasterStarlight,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when {
                    allDone -> "Thank you for watching. Your One Card Spread is ready to draw and reveal."
                    isSingleAd -> "Watch 1 full-screen rewarded video ad powered by Google AdMob to unlock your complete One Card Spread reading and guidance."
                    else -> "Watch $totalAdsRequired full-screen rewarded video ads powered by Google AdMob to unlock a complete One Card Spread reading."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MoonlitSilver,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            if (!allDone) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightSlate,
                    border = BorderStroke(
                        1.dp,
                        if (feedbackMessage != null || loadError != null) ChampagneHairline else SilverHairline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when {
                            isLoading || isShowingVideo -> {
                                CircularProgressIndicator(
                                    color = ChampagnePearl,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            isReady -> {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = AuroraMint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = ChampagnePearl,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = when {
                                isShowingVideo -> "Complete the full-screen video to earn your free reading."
                                feedbackMessage != null -> feedbackMessage!!
                                isLoading -> "Preparing your rewarded video ad…"
                                isReady -> "Rewarded video is ready to play."
                                loadError != null -> "Video ad unavailable right now ($loadError). Tap Retry to try again."
                                else -> "Loading Google AdMob rewarded video…"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isReady && feedbackMessage == null) PeriwinkleMist else MoonlitSilver
                        )
                    }
                }

                if (!isSingleAd) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (step in 1..totalAdsRequired) {
                            val completed = adsCompleted >= step
                            AdStepPill(
                                label = "Ad $step of $totalAdsRequired",
                                completed = completed,
                                active = isShowingVideo && step == adsCompleted + 1,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            when {
                allDone -> {
                    Button(
                        onClick = onUnlocked,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraMint,
                            contentColor = TwilightMidnight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ad_wall_reveal_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Enter One Card Spread", fontWeight = FontWeight.SemiBold)
                    }
                }
                isReady && !isShowingVideo -> {
                    Button(
                        onClick = {
                            val activity = context.findActivity()
                            if (activity == null) {
                                feedbackMessage = "Unable to open the video player right now. Please try again."
                                return@Button
                            }
                            feedbackMessage = null
                            isShowingVideo = true
                            AdMobManager.showRewardedAd(
                                activity = activity,
                                adUnitId = adUnitId,
                                onRewardEarned = {
                                    adsCompleted += 1
                                },
                                onDismissed = { earned ->
                                    isShowingVideo = false
                                    if (!earned && adsCompleted < totalAdsRequired) {
                                        feedbackMessage = "Watch the full video to unlock your free One Card Spread."
                                    } else {
                                        feedbackMessage = null
                                    }
                                },
                                onUnavailable = { reason ->
                                    isShowingVideo = false
                                    feedbackMessage = reason
                                }
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonlitSilver,
                            contentColor = TwilightMidnight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ad_wall_watch_button")
                    ) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isSingleAd) "Watch Video to Unlock Free" else "Watch Video ${adsCompleted + 1} of $totalAdsRequired",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                isLoading || isShowingVideo -> {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ad_wall_loading_button")
                    ) {
                        Text(if (isShowingVideo) "Video Playing…" else "Loading Rewarded Video…")
                    }
                }
                else -> {
                    Button(
                        onClick = {
                            feedbackMessage = null
                            AdMobManager.preloadRewardedAd(context, adUnitId, forceReload = true)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonlitSilver,
                            contentColor = TwilightMidnight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ad_wall_retry_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Retry Rewarded Video", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isShowingVideo,
                border = BorderStroke(1.dp, SilverHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(if (allDone) "Close" else "Maybe Later", color = MoonlitSilver)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Powered by Google AdMob",
                style = MaterialTheme.typography.labelSmall,
                color = MutedMoonGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun AdStepPill(
    label: String,
    completed: Boolean,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = when {
        completed -> AuroraMint.copy(alpha = 0.14f)
        active -> ChampagnePearl.copy(alpha = 0.16f)
        else -> MidnightSlate.copy(alpha = 0.7f)
    }
    val border = when {
        completed -> AuroraMint.copy(alpha = 0.5f)
        active -> ChampagneHairline
        else -> SilverHairline
    }
    val fg = when {
        completed -> AuroraMint
        active -> ChampagnePearl
        else -> MutedMoonGray
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = AuroraMint,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}
