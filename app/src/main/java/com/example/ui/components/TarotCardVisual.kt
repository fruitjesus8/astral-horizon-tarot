package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.TarotCard
import com.example.data.model.TarotSuit
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.ChampagneHairline
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.DustyRose
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairlineStrong
import com.example.ui.theme.SmokedIndigo
import com.example.ui.theme.TwilightDeep
import com.example.ui.theme.TwilightMidnight

private fun staticCardImageRes(card: TarotCard): Int {
    return card.bundledArtRes ?: R.drawable.img_tarot_card_back
}

@Composable
fun TarotCardBack(
    modifier: Modifier = Modifier,
    glow: Boolean = false
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_tarot_card_back)
    } else {
        null
    }

    val infinite = rememberInfiniteTransition(label = "card_back_shimmer")
    val shimmer by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_pos"
    )

    Surface(
        modifier = modifier.aspectRatio(0.68f),
        shape = RoundedCornerShape(14.dp),
        color = TwilightDeep,
        border = BorderStroke(
            width = if (glow) 1.5.dp else 1.dp,
            color = if (glow) ChampagnePearl.copy(alpha = 0.72f) else SilverHairlineStrong
        ),
        shadowElevation = if (glow) 10.dp else 4.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = R.drawable.img_tarot_card_back,
                contentDescription = "Face-down Astral Horizon tarot card",
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            if (glow) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MoonlitSilver.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                start = Offset(shimmer * 300f, 0f),
                                end = Offset(shimmer * 300f + 160f, 400f)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun TarotCardFace(
    card: TarotCard,
    reversed: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = when (card.suit) {
        TarotSuit.MAJOR -> ChampagnePearl
        TarotSuit.WANDS -> ChampagnePearl.copy(alpha = 0.9f)
        TarotSuit.CUPS -> PeriwinkleMist
        TarotSuit.SWORDS -> MoonlitSilver
        TarotSuit.PENTACLES -> ChampagnePearl
    }

    val artRes = staticCardImageRes(card)
    val previewPainter = if (LocalInspectionMode.current) painterResource(artRes) else null

    Surface(
        modifier = modifier.aspectRatio(0.68f),
        shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
        color = SmokedIndigo,
        border = BorderStroke(1.dp, if (card.isMajor) ChampagneHairline else SilverHairlineStrong),
        shadowElevation = if (compact) 4.dp else 10.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(MidnightSlate, TwilightMidnight, TwilightDeep)
                    )
                )
        ) {
            AsyncImage(
                model = artRes,
                contentDescription = "${card.name} tarot card illustration",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = if (reversed) 180f else 0f }
            )

            // Soft vignette + engraved title band so every card reads crisply
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to TwilightDeep.copy(alpha = 0.45f),
                            0.25f to Color.Transparent,
                            0.68f to Color.Transparent,
                            1f to TwilightDeep.copy(alpha = 0.92f)
                        )
                    )
            )

            // Top numeral badge
            Text(
                text = card.numeral,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (compact) 6.dp else 10.dp)
            )

            // Reversed orientation chip
            if (reversed) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = TwilightDeep.copy(alpha = 0.88f),
                    border = BorderStroke(0.8.dp, DustyRose.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(if (compact) 4.dp else 8.dp)
                ) {
                    Text(
                        text = if (compact) "R" else "REV",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 8.sp else 9.sp),
                        color = DustyRose,
                        modifier = Modifier.padding(horizontal = if (compact) 5.dp else 7.dp, vertical = 2.dp)
                    )
                }
            }

            // Bottom title plate
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = if (compact) 6.dp else 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.name,
                    style = if (compact) {
                        MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 12.sp
                        )
                    } else {
                        MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp)
                    },
                    color = AlabasterStarlight,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${card.suit.label} • ${card.element}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.copy(alpha = 0.88f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun FlippingTarotCard(
    card: TarotCard,
    reversed: Boolean,
    flipped: Boolean,
    compact: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current.density

    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "tarot_flip"
    )

    val liftScale by animateFloatAsState(
        targetValue = if (flipped) 1f else 0.96f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "tarot_lift"
    )

    val cardA11yLabel = if (flipped) {
        "${card.name}${if (reversed) ", reversed" else ", upright"}. Tap for meaning."
    } else {
        "Face-down tarot card. Tap to reveal."
    }

    Box(
        modifier = modifier
            .semantics { contentDescription = cardA11yLabel }
            .graphicsLayer {
                rotationY = rotation
                scaleX = liftScale
                scaleY = liftScale
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        if (rotation <= 90f) {
            TarotCardBack(glow = !flipped, modifier = Modifier.fillMaxWidth())
        } else {
            TarotCardFace(
                card = card,
                reversed = reversed,
                compact = compact,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationY = 180f }
            )
        }
    }
}
