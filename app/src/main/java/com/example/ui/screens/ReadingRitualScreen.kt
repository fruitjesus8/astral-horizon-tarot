package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DrawnCardSnapshot
import com.example.data.model.TarotReadingDoc
import com.example.ui.components.CelestialCard
import com.example.ui.components.CelestialDivider
import com.example.ui.components.FlippingTarotCard
import com.example.ui.components.TarotCardBack
import com.example.ui.components.TarotCardFace
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.ChampagneHairline
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.DustyRose
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.MutedMoonGray
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SmokedIndigo
import com.example.ui.theme.TwilightMidnight
import com.example.viewmodel.ReadingSessionUiState
import com.example.viewmodel.SummaryUiState

@Composable
fun ReadingRitualScreen(
    session: ReadingSessionUiState,
    onBack: () -> Unit,
    onShuffle: () -> Unit,
    onDrawCard: (Int) -> Unit,
    onFlipCard: (Int) -> Unit,
    onRevealAll: () -> Unit,
    onDismissFocusedCard: () -> Unit,
    onRetrySummary: () -> Unit,
    onShareReading: (TarotReadingDoc) -> Unit,
    onExportPdf: (TarotReadingDoc) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    BackHandler { onBack() }

    val shuffleScale by animateFloatAsState(
        targetValue = if (session.isShuffling) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "shuffle_scale"
    )

    val columns = when (session.spread.cardCount) {
        1 -> 1
        4 -> 2
        else -> 3
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ritual_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to spreads",
                            tint = MoonlitSilver
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.spread.title.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = AlabasterStarlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${session.intention.label} • ${session.drawnCards.size}/${session.spread.cardCount} drawn",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagnePearl,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!session.allCardsDrawn) {
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onShuffle()
                            },
                            border = BorderStroke(1.dp, SilverHairline),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shuffle_deck_button")
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (session.question.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SmokedIndigo.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, SilverHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "“${session.question}”",
                            style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                            color = PeriwinkleMist,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Spread Positions Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val rows = session.spread.positions.chunked(columns)
                    rows.forEach { rowPositions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (columns == 1) Arrangement.Center else Arrangement.spacedBy(10.dp)
                        ) {
                            rowPositions.forEach { pos ->
                                val drawn = session.drawnCards.getOrNull(pos.index)
                                Column(
                                    modifier = if (columns == 1) Modifier.widthIn(max = 220.dp).fillMaxWidth(0.62f) else Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = pos.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (drawn?.flipped == true) ChampagnePearl else MutedMoonGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    if (drawn != null) {
                                        val isLockedFinal = session.isLockedFinalCard(pos.index)
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            FlippingTarotCard(
                                                card = drawn.card,
                                                reversed = drawn.reversed,
                                                flipped = drawn.flipped,
                                                compact = columns > 1,
                                                onClick = { onFlipCard(pos.index) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("spread_slot_${pos.index}")
                                            )
                                            if (isLockedFinal) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = TwilightMidnight.copy(alpha = 0.88f),
                                                    border = BorderStroke(1.dp, ChampagneHairline),
                                                    modifier = Modifier
                                                        .align(Alignment.Center)
                                                        .padding(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = "Sealed final card",
                                                            tint = ChampagnePearl,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Text(
                                                            text = "FINAL",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ChampagnePearl
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = when {
                                                isLockedFinal -> "Unlock to reveal"
                                                drawn.flipped -> "Tap for meaning"
                                                else -> "Tap to reveal"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                isLockedFinal -> ChampagnePearl
                                                drawn.flipped -> PeriwinkleMist
                                                else -> MoonlitSilver
                                            }
                                        )
                                    } else {
                                        val isNext = pos.index == session.nextPositionIndex
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isNext) MidnightSlate.copy(alpha = 0.72f) else SmokedIndigo.copy(alpha = 0.4f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isNext) ChampagneHairline else SilverHairline
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(if (columns == 1) 290.dp else 148.dp)
                                        ) {
                                            Box(modifier = Modifier.fillMaxSize()) {
                                                AsyncImage(
                                                    model = R.drawable.img_tarot_card_back,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    alpha = if (isNext) 0.24f else 0.1f,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = "${pos.index + 1}",
                                                        style = MaterialTheme.typography.headlineMedium,
                                                        color = if (isNext) ChampagnePearl else MutedMoonGray
                                                    )
                                                    Text(
                                                        text = if (isNext) "Draw next" else "Awaiting",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isNext) AlabasterStarlight else MutedMoonGray,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            repeat(columns - rowPositions.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Fanned 78-Card Deck Picker when more cards need drawing
            if (!session.allCardsDrawn) {
                item {
                    val nextPos = session.spread.positions[session.nextPositionIndex]
                    CelestialCard(contentPadding = 14.dp) {
                        Text(
                            text = "DRAW FOR: ${nextPos.label.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagnePearl
                        )
                        Text(
                            text = nextPos.prompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMoonGray
                        )
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    scaleX = shuffleScale
                                    scaleY = shuffleScale
                                },
                            horizontalArrangement = Arrangement.spacedBy((-18).dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            val fanCards = session.deckOrder.take(18)
                            itemsIndexed(fanCards, key = { idx, c -> "${session.shuffleSeed}_${c.id}_$idx" }) { idx, _ ->
                                val tilt = (idx - 8.5f) * 1.1f
                                Box(
                                    modifier = Modifier
                                        .width(82.dp)
                                        .graphicsLayer { rotationZ = tilt }
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDrawCard(idx)
                                        }
                                        .testTag("deck_card_$idx")
                                ) {
                                    TarotCardBack(glow = idx % 3 == 0, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${session.deckOrder.size} cards remaining in the classic Rider-Waite deck. Tap any card to draw.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedMoonGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Reveal All / Unlock Final Card convenience button
            if (session.allCardsDrawn && !session.allCardsFlipped) {
                item {
                    val isFinalLocked = session.awaitingFinalUnlock
                    Button(
                        onClick = onRevealAll,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFinalLocked) ChampagnePearl else MoonlitSilver,
                            contentColor = TwilightMidnight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag(if (isFinalLocked) "unlock_final_card_button" else "reveal_all_button")
                    ) {
                        Icon(
                            imageVector = if (isFinalLocked) Icons.Rounded.Lock else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                isFinalLocked -> "Unlock & Reveal Final Card"
                                session.lockedUntilPaid -> "Reveal Preview Cards (Last Card Sealed)"
                                else -> "Reveal All Cards & Synthesize Spread"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Whole-Spread AI Summary Section
            item {
                AnimatedVisibility(
                    visible = session.allCardsFlipped,
                    enter = fadeIn() + slideInVertically { it / 4 }
                ) {
                    WholeSpreadSummarySection(
                        session = session,
                        onRetry = onRetrySummary,
                        onShare = { doc -> onShareReading(doc) },
                        onExportPdf = { doc -> onExportPdf(doc) },
                        onDone = onBack
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    // Individual Card Meaning Inspector Dialog
    val focusIdx = session.focusedCardIndex
    if (focusIdx != null && focusIdx in session.drawnCards.indices) {
        val drawn = session.drawnCards[focusIdx]
        Dialog(
            onDismissRequest = onDismissFocusedCard,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SmokedIndigo,
                border = BorderStroke(1.dp, ChampagneHairline),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${drawn.position.label.uppercase()} • ${if (drawn.reversed) "REVERSED" else "UPRIGHT"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (drawn.reversed) DustyRose else ChampagnePearl
                    )
                    Spacer(Modifier.height(10.dp))
                    TarotCardFace(
                        card = drawn.card,
                        reversed = drawn.reversed,
                        compact = false,
                        modifier = Modifier.width(190.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = drawn.card.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AlabasterStarlight,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${drawn.card.suit.label} • ${drawn.card.element} • ${drawn.card.astrology}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PeriwinkleMist
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = drawn.activeKeywords,
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagnePearl,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    CelestialDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = drawn.activeMeaning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonlitSilver,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Imagery: ${drawn.card.symbolism}",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MutedMoonGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onDismissFocusedCard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonlitSilver,
                            contentColor = TwilightMidnight
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Return to Spread", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WholeSpreadSummarySection(
    session: ReadingSessionUiState,
    onRetry: () -> Unit,
    onShare: (TarotReadingDoc) -> Unit,
    onExportPdf: (TarotReadingDoc) -> Unit,
    onDone: () -> Unit
) {
    CelestialCard(highlighted = true) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChampagnePearl, modifier = Modifier.size(18.dp))
            Text(
                text = "WHOLE-SPREAD SYNTHESIS",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagnePearl
            )
        }
        Spacer(Modifier.height(12.dp))

        when (val state = session.summaryState) {
            is SummaryUiState.Idle, is SummaryUiState.Streaming -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MoonlitSilver,
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Weaving your ${session.spread.cardCount} cards into one luminous reading…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonlitSilver
                    )
                }
            }
            is SummaryUiState.Error -> {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DustyRose
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = MoonlitSilver, contentColor = TwilightMidnight),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry Synthesis")
                }
            }
            is SummaryUiState.Ready -> {
                val s = state.summary
                Text(
                    text = s.headline,
                    style = MaterialTheme.typography.headlineMedium,
                    color = AlabasterStarlight
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = s.overallTheme,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoonlitSilver
                )
                if (s.cardInterplay.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text("INTERPLAY", style = MaterialTheme.typography.labelSmall, color = PeriwinkleMist)
                    Spacer(Modifier.height(4.dp))
                    Text(s.cardInterplay, style = MaterialTheme.typography.bodyMedium, color = MutedMoonGray)
                }
                if (s.positionInsights.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("POSITION THREADS", style = MaterialTheme.typography.labelSmall, color = ChampagnePearl)
                    Spacer(Modifier.height(6.dp))
                    s.positionInsights.forEach { insight ->
                        Text(
                            text = "• $insight",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonlitSilver,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
                if (s.dailyGuidance.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PeriwinkleMist.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PeriwinkleMist.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("DAILY GUIDANCE", style = MaterialTheme.typography.labelSmall, color = PeriwinkleMist)
                            Spacer(Modifier.height(4.dp))
                            Text(s.dailyGuidance, style = MaterialTheme.typography.bodyMedium, color = AlabasterStarlight)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = AuroraMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.savedReadingId != null) "Archived to your reading history" else "Ready to share & export",
                        style = MaterialTheme.typography.labelSmall,
                        color = AuroraMint
                    )
                }

                val exportDoc = TarotReadingDoc(
                    id = state.savedReadingId ?: "",
                    spreadId = session.spread.id,
                    spreadTitle = session.spread.title,
                    cardCount = session.drawnCards.size.toLong(),
                    intention = session.intention.label,
                    question = session.question.takeIf { it.isNotBlank() },
                    paymentSource = session.paymentSource,
                    drawnCards = session.drawnCards.map {
                        DrawnCardSnapshot(
                            cardId = it.card.id,
                            cardName = it.card.name,
                            arcana = if (it.card.isMajor) "Major Arcana" else "Minor Arcana",
                            suit = it.card.suit.label,
                            numeral = it.card.numeral,
                            positionLabel = it.position.label,
                            reversed = it.reversed,
                            keywords = it.activeKeywords,
                            meaning = it.activeMeaning
                        )
                    },
                    summaryHeadline = s.headline,
                    summaryTheme = s.overallTheme,
                    summaryInterplay = s.cardInterplay,
                    summaryGuidance = s.dailyGuidance,
                    positionInsights = s.positionInsights
                )

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onShare(exportDoc) },
                        border = BorderStroke(1.dp, SilverHairline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                    Button(
                        onClick = { onExportPdf(exportDoc) },
                        colors = ButtonDefaults.buttonColors(containerColor = MoonlitSilver, contentColor = TwilightMidnight),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save PDF")
                    }
                }
                TextButton(
                    onClick = onDone,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .height(48.dp)
                ) {
                    Text("Return to Spreads", color = PeriwinkleMist)
                }
            }
        }
    }
}
