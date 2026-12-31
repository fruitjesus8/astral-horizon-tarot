package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CelestialCalendar
import com.example.data.model.MajorArcanaCatalog
import com.example.data.model.ReadingIntention
import com.example.data.model.SpreadsCatalog
import com.example.data.model.TarotSpread
import com.example.data.model.UserProfileDoc
import com.example.ui.components.CelestialCard
import com.example.ui.components.MoonPhasePill
import com.example.ui.components.TarotCardFace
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpreadsHomeScreen(
    profile: UserProfileDoc?,
    isGuest: Boolean = false,
    onStartPreview: (TarotSpread, ReadingIntention, String) -> Unit,
    onOpenAdWall: (TarotSpread, ReadingIntention, String) -> Unit,
    onStartWithCredit: (TarotSpread, ReadingIntention, String, Boolean) -> Unit,
    onBuySingleReading: (TarotSpread, ReadingIntention, String) -> Unit,
    onSubscribe: (TarotSpread?, ReadingIntention?, String) -> Unit,
    onRequestSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val spreads = remember { SpreadsCatalog.spreads }
    val starCard = remember { MajorArcanaCatalog.cards.first { it.id == "major_17" } }
    var selectedSpread by remember { mutableStateOf<TarotSpread?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ASTRAL HORIZON",
                                style = MaterialTheme.typography.headlineLarge,
                                color = AlabasterStarlight
                            )
                            Text(
                                text = CelestialCalendar.currentYearMonthUtc(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMoonGray
                            )
                        }
                        MoonPhasePill()
                    }
                    Spacer(Modifier.height(16.dp))

                    // Editorial hero banner featuring bundled static Rider-Waite art
                    CelestialCard(highlighted = true, contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TarotCardFace(
                                card = starCard,
                                compact = true,
                                modifier = Modifier.width(86.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DAILY SANCTUARY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagnePearl
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "7 Guided Rider-Waite Spreads",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AlabasterStarlight
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Free 1-card daily pull, spreads from $1.99, or $14.99/mo membership with weekly Solar Return Snapshot & birthdate-calibrated horoscopes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonlitSilver
                                )
                                Spacer(Modifier.height(10.dp))
                                EntitlementSummaryRow(
                                    profile = profile,
                                    isGuest = isGuest,
                                    onSubscribe = { onSubscribe(null, null, "") },
                                    onSignIn = onRequestSignIn
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CHOOSE YOUR SPREAD",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagnePearl
                    )
                    Text(
                        text = "1 Ad • $1.99–$6.99 • $14.99/mo",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedMoonGray
                    )
                }
            }

            items(spreads, key = { it.id }) { spread ->
                val weeklyReady = spread.weeklySubEligible && (profile?.hasWeeklySixSpreadCredit == true)
                CelestialCard(
                    highlighted = weeklyReady,
                    onClick = { selectedSpread = spread },
                    modifier = Modifier.testTag("spread_card_${spread.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = spread.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AlabasterStarlight
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = spread.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = PeriwinkleMist
                            )
                        }
                        val isHighlightedBadge = weeklyReady || spread.requiresAdWall
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isHighlightedBadge) AuroraMint.copy(alpha = 0.16f) else MidnightSlate,
                            border = BorderStroke(
                                1.dp,
                                if (isHighlightedBadge) AuroraMint.copy(alpha = 0.45f) else if (spread.subscriptionOnly) ChampagneHairline else SilverHairline
                            )
                        ) {
                            Text(
                                text = when {
                                    weeklyReady -> "WEEKLY CREDIT"
                                    spread.requiresAdWall -> if (spread.adUnlockCount == 1) "1 AD • FREE" else "${spread.adUnlockCount} ADS • FREE"
                                    spread.subscriptionOnly -> "$14.99/MO PLAN"
                                    else -> spread.formattedPrice
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isHighlightedBadge) AuroraMint else ChampagnePearl,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = spread.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedMoonGray
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        spread.positions.forEach { pos ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = TwilightMidnight.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, SilverHairline)
                            ) {
                                Text(
                                    text = "${pos.index + 1}. ${pos.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoonlitSilver,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    selectedSpread?.let { spread ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var chosenIntention by remember(spread.id) { mutableStateOf(ReadingIntention.DAILY_BALANCE) }
        var question by remember(spread.id) { mutableStateOf("") }
        val hasWeeklyForThis = spread.weeklySubEligible && (profile?.hasWeeklySixSpreadCredit == true)
        val hasSingleCredit = (profile?.singleCredits ?: 0L) > 0L

        ModalBottomSheet(
            onDismissRequest = { selectedSpread = null },
            sheetState = sheetState,
            containerColor = SmokedIndigo,
            contentColor = AlabasterStarlight
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Layers, contentDescription = null, tint = ChampagnePearl, modifier = Modifier.size(20.dp))
                    Text(
                        text = spread.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AlabasterStarlight
                    )
                }
                Text(
                    text = "${spread.cardCount} Rider-Waite cards • ${spread.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PeriwinkleMist
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "SELECT FOCUS INTENTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagnePearl
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReadingIntention.entries.forEach { intent ->
                        val selected = chosenIntention == intent
                        FilterChip(
                            selected = selected,
                            onClick = { chosenIntention = intent },
                            label = {
                                Text(
                                    text = intent.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MoonlitSilver,
                                selectedLabelColor = TwilightMidnight,
                                containerColor = MidnightSlate,
                                labelColor = MoonlitSilver
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = SilverHairline,
                                selectedBorderColor = MoonlitSilver
                            ),
                            modifier = Modifier.testTag("intention_chip_${intent.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = question,
                    onValueChange = { if (it.length <= 280) question = it },
                    label = { Text("Optional question for the deck") },
                    placeholder = { Text("What insight should today bring into focus?") },
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MoonlitSilver,
                        unfocusedBorderColor = SilverHairline,
                        focusedTextColor = AlabasterStarlight,
                        unfocusedTextColor = AlabasterStarlight,
                        focusedLabelColor = MoonlitSilver,
                        unfocusedLabelColor = MutedMoonGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reading_question_input")
                )

                Spacer(Modifier.height(18.dp))

                if (spread.requiresAdWall) {
                    Button(
                        onClick = {
                            selectedSpread = null
                            onOpenAdWall(spread, chosenIntention, question)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuroraMint,
                            contentColor = TwilightMidnight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_ad_wall_button")
                    ) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (spread.adUnlockCount == 1) "Watch 1 Ad to Unlock Free" else "Watch ${spread.adUnlockCount} Ads to Unlock Free",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (spread.adUnlockCount == 1) {
                            "View 1 short ad to reveal your full One Card Spread reading and guidance."
                        } else {
                            "Watch ${spread.adUnlockCount} short ads to reveal your full One Card Spread reading and guidance."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedMoonGray
                    )
                } else if (isGuest) {
                    if (spread.subscriptionOnly) {
                        Button(
                            onClick = {
                                selectedSpread = null
                                onRequestSignIn()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlitSilver,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("guest_subscribe_solar_button")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sign In & Subscribe — $14.99/mo", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Subscriber exclusive: 1 Solar Return Snapshot reading per week starting immediately, plus birthdate-accurate daily horoscopes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMoonGray
                        )
                    } else {
                        Button(
                            onClick = {
                                selectedSpread = null
                                onStartPreview(spread, chosenIntention, question)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlitSilver,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_preview_reading_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Draw Cards & Preview Free", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Flip cards 1–${spread.cardCount - 1} right away. Sign in & pay ${spread.formattedPrice} before revealing your final card.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMoonGray
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                selectedSpread = null
                                onRequestSignIn()
                            },
                            border = BorderStroke(1.dp, SilverHairline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Sign in with Google", color = MoonlitSilver)
                        }
                    }
                } else if (spread.subscriptionOnly) {
                    if (hasWeeklyForThis) {
                        Button(
                            onClick = {
                                selectedSpread = null
                                onStartWithCredit(spread, chosenIntention, question, true)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AuroraMint,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("redeem_weekly_credit_button")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use Weekly Solar Return Credit", fontWeight = FontWeight.SemiBold)
                        }
                    } else if (profile?.hasActiveHoroscopeAccess == true) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightSlate,
                            border = BorderStroke(1.dp, ChampagneHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "You've used this week's Solar Return Snapshot reading. Your next reading unlocks on ${CelestialCalendar.formatReadableDate(profile.weeklyResetEpochMs)}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagnePearl,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                selectedSpread = null
                                onSubscribe(spread, chosenIntention, question)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlitSilver,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("sheet_subscribe_button")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Subscribe — $14.99/mo (1 Reading/Week)", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Start your first Solar Return Snapshot immediately upon subscribing, plus daily horoscopes tailored to your birthdate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMoonGray
                        )
                    }
                } else {
                    if (hasSingleCredit) {
                        Button(
                            onClick = {
                                selectedSpread = null
                                onStartWithCredit(spread, chosenIntention, question, false)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MoonlitSilver,
                                contentColor = TwilightMidnight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("redeem_single_credit_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Use 1 Reading Credit (${profile?.singleCredits ?: 0} left)", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    Button(
                        onClick = {
                            selectedSpread = null
                            onStartPreview(spread, chosenIntention, question)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasSingleCredit) MidnightSlate else MoonlitSilver,
                            contentColor = if (hasSingleCredit) AlabasterStarlight else TwilightMidnight
                        ),
                        border = if (hasSingleCredit) BorderStroke(1.dp, SilverHairline) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_preview_reading_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Preview Reading • Pay ${spread.formattedPrice} at Final Card", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            selectedSpread = null
                            onBuySingleReading(spread, chosenIntention, question)
                        },
                        border = BorderStroke(1.dp, SilverHairline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("buy_single_reading_button")
                    ) {
                        Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = MoonlitSilver, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Unlock Full Reading Now — ${spread.formattedPrice}", color = MoonlitSilver, style = MaterialTheme.typography.labelMedium)
                    }

                    if (profile?.hasActiveHoroscopeAccess != true) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                selectedSpread = null
                                onSubscribe(null, null, "")
                            },
                            border = BorderStroke(1.dp, ChampagneHairline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sheet_subscribe_button")
                        ) {
                            Text(
                                text = "Membership $14.99/mo • Weekly Solar Return + Horoscope",
                                color = ChampagnePearl,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntitlementSummaryRow(
    profile: UserProfileDoc?,
    isGuest: Boolean,
    onSubscribe: () -> Unit,
    onSignIn: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isGuest) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MidnightSlate,
                border = BorderStroke(1.dp, ChampagneHairline)
            ) {
                Text(
                    text = "Preview Mode",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagnePearl,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            OutlinedButton(
                onClick = onSignIn,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                border = BorderStroke(1.dp, SilverHairline),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Sign In", style = MaterialTheme.typography.labelSmall, color = MoonlitSilver)
            }
            return
        }
        val activeMember = profile?.hasActiveHoroscopeAccess == true
        Surface(
            shape = RoundedCornerShape(50),
            color = if (activeMember) AuroraMint.copy(alpha = 0.16f) else MidnightSlate,
            border = BorderStroke(1.dp, if (activeMember) AuroraMint.copy(alpha = 0.45f) else ChampagneHairline)
        ) {
            Text(
                text = when {
                    activeMember && profile?.hasWeeklySixSpreadCredit == true -> "Solar Return Ready"
                    activeMember -> "Member Active"
                    else -> "Join $14.99/mo"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (activeMember) AuroraMint else ChampagnePearl,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
        val credits = profile?.singleCredits ?: 0L
        if (credits > 0L) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MidnightSlate,
                border = BorderStroke(1.dp, SilverHairline)
            ) {
                Text(
                    text = "$credits credit${if (credits == 1L) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlitSilver,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        } else if (!activeMember) {
            OutlinedButton(
                onClick = onSubscribe,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                border = BorderStroke(1.dp, SilverHairline),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Unlock", style = MaterialTheme.typography.labelSmall, color = MoonlitSilver)
            }
        }
    }
}
