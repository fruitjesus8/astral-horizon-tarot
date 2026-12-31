package com.example.ui.components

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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CelestialCalendar
import com.example.data.model.HoroscopeDoc
import com.example.data.model.TarotReadingDoc
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.DustyRose
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.MutedMoonGray
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SmokedIndigo
import com.example.ui.theme.TwilightMidnight

@Composable
fun ReadingDetailDialog(
    reading: TarotReadingDoc,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = SmokedIndigo,
            border = BorderStroke(1.dp, SilverHairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reading.spreadTitle.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = AlabasterStarlight
                        )
                        Text(
                            text = "${CelestialCalendar.formatReadableDate(reading.createdAt?.toDate()?.time ?: 0L)} • ${reading.intention}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagnePearl
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close reading", tint = MoonlitSilver)
                    }
                }

                if (!reading.question.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "“${reading.question}”",
                        style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                        color = PeriwinkleMist
                    )
                }

                Spacer(Modifier.height(14.dp))
                CelestialDivider()
                Spacer(Modifier.height(14.dp))

                Text(
                    text = reading.summaryHeadline,
                    style = MaterialTheme.typography.titleMedium,
                    color = AlabasterStarlight
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = reading.summaryTheme,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoonlitSilver
                )

                if (reading.summaryInterplay.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "CARD INTERPLAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagnePearl
                    )
                    Text(
                        text = reading.summaryInterplay,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedMoonGray
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "DRAWN CARDS (${reading.drawnCards.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagnePearl
                )
                Spacer(Modifier.height(8.dp))
                reading.drawnCards.forEach { card ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TwilightMidnight.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, SilverHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${card.positionLabel} — ${card.cardName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AlabasterStarlight,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (card.reversed) "Reversed" else "Upright",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (card.reversed) DustyRose else PeriwinkleMist
                                )
                            }
                            Text(
                                text = card.keywords,
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagnePearl
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = card.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMoonGray
                            )
                        }
                    }
                }

                if (reading.summaryGuidance.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PeriwinkleMist.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PeriwinkleMist.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("DAILY GUIDANCE", style = MaterialTheme.typography.labelSmall, color = PeriwinkleMist)
                            Spacer(Modifier.height(4.dp))
                            Text(reading.summaryGuidance, style = MaterialTheme.typography.bodyMedium, color = AlabasterStarlight)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, SilverHairline)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                    Button(
                        onClick = onExportPdf,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoonlitSilver,
                            contentColor = TwilightMidnight
                        )
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save PDF")
                    }
                }
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = DustyRose, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete Reading", color = DustyRose)
                }
            }
        }
    }
}

@Composable
fun HoroscopeDetailDialog(
    horoscope: HoroscopeDoc,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = SmokedIndigo,
            border = BorderStroke(1.dp, SilverHairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${horoscope.zodiacSign} • ${horoscope.dateKey}",
                            style = MaterialTheme.typography.titleLarge,
                            color = AlabasterStarlight
                        )
                        Text(
                            text = horoscope.moonPhase,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagnePearl
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close horoscope", tint = MoonlitSilver)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(horoscope.headline, style = MaterialTheme.typography.headlineSmall, color = PeriwinkleMist)
                Spacer(Modifier.height(8.dp))
                Text(horoscope.overview, style = MaterialTheme.typography.bodyMedium, color = MoonlitSilver)
                Spacer(Modifier.height(12.dp))
                Text("Love: ${horoscope.loveInsight}", style = MaterialTheme.typography.bodySmall, color = MutedMoonGray)
                Spacer(Modifier.height(6.dp))
                Text("Career: ${horoscope.careerInsight}", style = MaterialTheme.typography.bodySmall, color = MutedMoonGray)
                Spacer(Modifier.height(6.dp))
                Text("Wellness: ${horoscope.wellnessInsight}", style = MaterialTheme.typography.bodySmall, color = MutedMoonGray)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Lucky Element: ${horoscope.luckyElement}  •  Number: ${horoscope.luckyNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagnePearl
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "“${horoscope.mantra}”",
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                    color = AlabasterStarlight
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, SilverHairline)) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                    Button(
                        onClick = onExportPdf,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MoonlitSilver, contentColor = TwilightMidnight)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save PDF")
                    }
                }
                TextButton(onClick = onDelete, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = DustyRose, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Delete Horoscope", color = DustyRose)
                }
            }
        }
    }
}
