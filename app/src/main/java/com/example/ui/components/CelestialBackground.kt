package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CelestialCalendar
import com.example.ui.theme.ChampagneHairline
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SmokedIndigo
import com.example.ui.theme.TwilightDeep
import com.example.ui.theme.TwilightMidnight
import com.example.ui.theme.TwilightNebula
import kotlin.math.sin
import kotlin.random.Random

private data class StarPoint(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float,
    val speed: Float,
    val warm: Boolean
)

@Composable
fun CelestialBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val stars = remember {
        val rng = Random(4207L)
        List(64) {
            StarPoint(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 0.8f + rng.nextFloat() * 1.9f,
                phase = rng.nextFloat() * 6.283f,
                speed = 0.6f + rng.nextFloat() * 1.2f,
                warm = rng.nextFloat() < 0.22f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "starfield")
    val tick by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_twinkle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(TwilightDeep, TwilightMidnight, TwilightNebula, TwilightMidnight)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle moonlit nebula halo at upper right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PeriwinkleMist.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.12f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.82f, size.height * 0.12f)
            )

            // Secondary quiet indigo depth at lower left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChampagnePearl.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.84f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.15f, size.height * 0.84f)
            )

            // Fine celestial orbital arc at top
            drawCircle(
                color = MoonlitSilver.copy(alpha = 0.05f),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.5f, -size.width * 0.25f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )

            // Twinkling stars
            stars.forEach { star ->
                val pulse = 0.28f + 0.65f * ((sin(tick * star.speed + star.phase) + 1f) * 0.5f)
                val baseColor = if (star.warm) ChampagnePearl else MoonlitSilver
                drawCircle(
                    color = baseColor.copy(alpha = pulse * 0.7f),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(star.xFrac * size.width, star.yFrac * size.height)
                )
            }
        }
        content()
    }
}

@Composable
fun CelestialCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = if (highlighted) {
        BorderStroke(1.dp, ChampagneHairline)
    } else {
        BorderStroke(1.dp, SilverHairline)
    }
    val containerColor = if (highlighted) {
        SmokedIndigo.copy(alpha = 0.96f)
    } else {
        SmokedIndigo.copy(alpha = 0.82f)
    }
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = border,
        tonalElevation = if (highlighted) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun MoonPhasePill(
    moon: CelestialCalendar.MoonInfo = remember { CelestialCalendar.currentMoonPhase() },
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(50),
        color = TwilightNebula.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, SilverHairline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = moon.symbol, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "${moon.phaseName} • ${moon.illuminationPct}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun CelestialDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp),
        color = SilverHairline
    )
}
