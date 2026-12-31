package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CelestialCalendar
import com.example.data.model.HoroscopeDoc
import com.example.data.model.MajorArcanaCatalog
import com.example.data.model.UserProfileDoc
import com.example.data.model.ZodiacSign
import com.example.ui.components.BirthDatePickerModal
import com.example.ui.components.CelestialCard
import com.example.ui.components.MoonPhasePill
import com.example.ui.components.TarotCardFace
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.ChampagneHairline
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.DustyRose
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.MutedMoonGray
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.TwilightMidnight
import com.example.viewmodel.HoroscopeGenState

@Composable
fun HoroscopeScreen(
    profile: UserProfileDoc?,
    savedHoroscopes: List<HoroscopeDoc>,
    genState: HoroscopeGenState,
    onSelectSign: (ZodiacSign) -> Unit,
    onSaveBirthDate: (String) -> Unit,
    onSyncSign: (ZodiacSign, List<HoroscopeDoc>, Boolean) -> Unit,
    onGenerate: (ZodiacSign, Boolean, String) -> Unit,
    onUpgrade: () -> Unit,
    onShare: (HoroscopeDoc) -> Unit,
    onExportPdf: (HoroscopeDoc) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedSign = profile?.zodiacEnum ?: ZodiacSign.LIBRA
    val hasAccess = profile?.hasActiveHoroscopeAccess == true
    val birthDate = profile?.birthDate.orEmpty()
    val hasBirthDate = profile?.hasBirthDate == true
    var showBirthDatePicker by remember { mutableStateOf(false) }
    val moonCard = remember { MajorArcanaCatalog.cards.first { it.id == "major_18" } }

    LaunchedEffect(selectedSign, savedHoroscopes, hasAccess) {
        onSyncSign(selectedSign, savedHoroscopes, hasAccess)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DAILY HOROSCOPE",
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
            }

            // 12 Zodiac Sign Picker
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ZodiacSign.entries, key = { it.name }) { sign ->
                        val selected = sign == selectedSign
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSign(sign) },
                            label = {
                                Text(
                                    text = "${sign.symbol} ${sign.displayName}",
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
                            modifier = Modifier.testTag("zodiac_chip_${sign.name.lowercase()}")
                        )
                    }
                }
            }

            if (!hasAccess) {
                item {
                    CelestialCard(highlighted = true, contentPadding = 22.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TarotCardFace(
                                card = moonCard,
                                compact = true,
                                modifier = Modifier.width(120.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = ChampagnePearl,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Subscriber Celestial Reading",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AlabasterStarlight,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Daily personalized horoscopes for ${selectedSign.displayName} (${selectedSign.dateRange}) are included with Astral Horizon Membership ($14.99/mo), along with 1 weekly Solar Return Snapshot reading starting the moment you subscribe.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedMoonGray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            Button(
                                onClick = onUpgrade,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MoonlitSilver,
                                    contentColor = TwilightMidnight
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("horoscope_upgrade_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Unlock Membership — $14.99/mo", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                // Ask subscribers for their birthdate for more accurate daily horoscopes
                item {
                    if (!hasBirthDate) {
                        CelestialCard(highlighted = true, contentPadding = 16.dp) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cake,
                                    contentDescription = null,
                                    tint = ChampagnePearl,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "When is your birthday?",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AlabasterStarlight
                                    )
                                    Text(
                                        text = "Share your birthdate so we can align your daily horoscope with your exact solar degree and decan.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoonlitSilver
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { showBirthDatePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagnePearl,
                                    contentColor = TwilightMidnight
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("horoscope_enter_birthdate_button")
                            ) {
                                Icon(Icons.Rounded.Cake, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Enter Birthdate", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        CelestialCard(contentPadding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cake,
                                        contentDescription = null,
                                        tint = ChampagnePearl,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Birthdate: ${CelestialCalendar.formatIsoBirthDateReadable(birthDate)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MoonlitSilver
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showBirthDatePicker = true },
                                    border = BorderStroke(1.dp, SilverHairline),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("horoscope_edit_birthdate_button")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                item {
                    when (val state = genState) {
                        is HoroscopeGenState.Idle -> {
                            CelestialCard(highlighted = true, contentPadding = 20.dp) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = selectedSign.symbol,
                                        style = MaterialTheme.typography.displayLarge,
                                        color = ChampagnePearl
                                    )
                                    Text(
                                        text = "${selectedSign.displayName} • ${selectedSign.element}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = AlabasterStarlight
                                    )
                                    Text(
                                        text = selectedSign.dateRange,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedMoonGray
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    Button(
                                        onClick = { onGenerate(selectedSign, false, birthDate) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MoonlitSilver,
                                            contentColor = TwilightMidnight
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("generate_horoscope_button")
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Reveal Today's ${selectedSign.displayName} Reading", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                        is HoroscopeGenState.Loading -> {
                            CelestialCard(highlighted = true) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = MoonlitSilver,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "Charting ${selectedSign.displayName} transits…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MoonlitSilver
                                    )
                                }
                            }
                        }
                        is HoroscopeGenState.Error -> {
                            CelestialCard {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DustyRose
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { onGenerate(selectedSign, true, birthDate) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MoonlitSilver,
                                        contentColor = TwilightMidnight
                                    ),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retry Horoscope")
                                }
                            }
                        }
                        is HoroscopeGenState.Ready -> {
                            val h = state.entry
                            CelestialCard(highlighted = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedSign.symbol}  ${selectedSign.displayName.uppercase()}  •  ${h.dateKey}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagnePearl
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MidnightSlate,
                                        border = BorderStroke(1.dp, ChampagneHairline)
                                    ) {
                                        Text(
                                            text = "${h.luckyElement} • #${h.luckyNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagnePearl,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = h.headline,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AlabasterStarlight
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = h.overview,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MoonlitSilver
                                )
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = PeriwinkleMist.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, PeriwinkleMist.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "“${h.mantra}”",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                                        color = AlabasterStarlight,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            InsightBlock(Icons.Rounded.Favorite, "Love & Connection", h.loveInsight)
                            Spacer(Modifier.height(10.dp))
                            InsightBlock(Icons.Rounded.WorkOutline, "Career & Purpose", h.careerInsight)
                            Spacer(Modifier.height(10.dp))
                            InsightBlock(Icons.Rounded.SelfImprovement, "Wellness & Intuition", h.wellnessInsight)
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onShare(h) },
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
                                    onClick = { onExportPdf(h) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MoonlitSilver,
                                        contentColor = TwilightMidnight
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save PDF")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { onGenerate(selectedSign, true, birthDate) },
                                border = BorderStroke(1.dp, SilverHairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Refresh Reading")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showBirthDatePicker) {
        BirthDatePickerModal(
            initialIsoDate = birthDate,
            onDismiss = { showBirthDatePicker = false },
            onConfirmIsoDate = { iso -> onSaveBirthDate(iso) }
        )
    }
}

@Composable
private fun InsightBlock(
    icon: ImageVector,
    title: String,
    body: String
) {
    CelestialCard(contentPadding = 14.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PeriwinkleMist, modifier = Modifier.size(18.dp))
            Text(title.uppercase(), style = MaterialTheme.typography.labelMedium, color = PeriwinkleMist)
        }
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MoonlitSilver)
    }
}
