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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CelestialCalendar
import com.example.data.model.HoroscopeDoc
import com.example.data.model.TarotReadingDoc
import com.example.ui.components.CelestialCard
import com.example.ui.components.HoroscopeDetailDialog
import com.example.ui.components.ReadingDetailDialog
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.MutedMoonGray
import com.example.ui.theme.PeriwinkleMist
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.TwilightMidnight

private enum class HistoryFilter(val label: String) {
    ALL("All"),
    TAROT("Tarot"),
    HOROSCOPES("Horoscopes")
}

private sealed interface HistoryRow {
    val sortTimeMs: Long
    val key: String

    data class TarotRow(val doc: TarotReadingDoc) : HistoryRow {
        override val sortTimeMs: Long = doc.createdAt?.toDate()?.time ?: 0L
        override val key: String = "t_${doc.id}"
    }

    data class HoroscopeRowItem(val doc: HoroscopeDoc) : HistoryRow {
        override val sortTimeMs: Long = doc.createdAt?.toDate()?.time ?: 0L
        override val key: String = "h_${doc.id}"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryDashboardScreen(
    readings: List<TarotReadingDoc>,
    horoscopes: List<HoroscopeDoc>,
    onDeleteReading: (String) -> Unit,
    onDeleteHoroscope: (String) -> Unit,
    onShareReading: (TarotReadingDoc) -> Unit,
    onShareHoroscope: (HoroscopeDoc) -> Unit,
    onExportReadingPdf: (TarotReadingDoc) -> Unit,
    onExportHoroscopePdf: (HoroscopeDoc) -> Unit,
    onShareAll: (List<TarotReadingDoc>, List<HoroscopeDoc>) -> Unit,
    onExportAllPdf: (List<TarotReadingDoc>, List<HoroscopeDoc>) -> Unit,
    onExportAllJson: (List<TarotReadingDoc>, List<HoroscopeDoc>) -> Unit,
    onExportAllCsv: (List<TarotReadingDoc>, List<HoroscopeDoc>) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }
    var search by remember { mutableStateOf("") }
    var activeReading by remember { mutableStateOf<TarotReadingDoc?>(null) }
    var activeHoroscope by remember { mutableStateOf<HoroscopeDoc?>(null) }

    val filteredReadings = remember(readings, search) {
        val q = search.trim()
        if (q.isEmpty()) readings
        else readings.filter {
            it.spreadTitle.contains(q, true) ||
                it.intention.contains(q, true) ||
                it.summaryHeadline.contains(q, true) ||
                it.drawnCards.any { c -> c.cardName.contains(q, true) }
        }
    }

    val filteredHoroscopes = remember(horoscopes, search) {
        val q = search.trim()
        if (q.isEmpty()) horoscopes
        else horoscopes.filter {
            it.zodiacSign.contains(q, true) ||
                it.headline.contains(q, true) ||
                it.overview.contains(q, true) ||
                it.dateKey.contains(q, true)
        }
    }

    val rows = remember(filter, filteredReadings, filteredHoroscopes) {
        buildList {
            if (filter == HistoryFilter.ALL || filter == HistoryFilter.TAROT) {
                addAll(filteredReadings.map { HistoryRow.TarotRow(it) })
            }
            if (filter == HistoryFilter.ALL || filter == HistoryFilter.HOROSCOPES) {
                addAll(filteredHoroscopes.map { HistoryRow.HoroscopeRowItem(it) })
            }
        }.sortedByDescending { it.sortTimeMs }
    }

    val totalCardsDrawn = remember(readings) { readings.sumOf { it.cardCount.toInt() } }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "ARCHIVE & HISTORY",
                    style = MaterialTheme.typography.headlineLarge,
                    color = AlabasterStarlight
                )
                Text(
                    text = "Every tarot spread and daily horoscope preserved in your cloud journal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedMoonGray
                )
            }

            // Stats row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile("Readings", readings.size.toString(), Modifier.weight(1f))
                    StatTile("Cards Drawn", totalCardsDrawn.toString(), Modifier.weight(1f))
                    StatTile("Horoscopes", horoscopes.size.toString(), Modifier.weight(1f))
                }
            }

            // Batch Export Controls
            item {
                CelestialCard(contentPadding = 14.dp) {
                    Text(
                        text = "EXPORT ARCHIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagnePearl
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onShareAll(filteredReadings, filteredHoroscopes) },
                            enabled = rows.isNotEmpty(),
                            border = BorderStroke(1.dp, SilverHairline),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("export_share_all_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onExportAllPdf(filteredReadings, filteredHoroscopes) },
                            enabled = rows.isNotEmpty(),
                            border = BorderStroke(1.dp, SilverHairline),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("export_pdf_all_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PDF", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onExportAllJson(filteredReadings, filteredHoroscopes) },
                            enabled = rows.isNotEmpty(),
                            border = BorderStroke(1.dp, SilverHairline),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("export_json_all_button")
                        ) {
                            Icon(Icons.Rounded.DataObject, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("JSON", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onExportAllCsv(filteredReadings, filteredHoroscopes) },
                            enabled = rows.isNotEmpty(),
                            border = BorderStroke(1.dp, SilverHairline),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("export_csv_all_button")
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CSV", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Search & Filters
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MutedMoonGray) },
                    placeholder = { Text("Search spreads, cards, or zodiac signs…") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MoonlitSilver,
                        unfocusedBorderColor = SilverHairline,
                        focusedTextColor = AlabasterStarlight,
                        unfocusedTextColor = AlabasterStarlight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HistoryFilter.entries.forEach { f ->
                        val selected = f == filter
                        FilterChip(
                            selected = selected,
                            onClick = { filter = f },
                            label = { Text(f.label) },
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
                            )
                        )
                    }
                }
            }

            if (rows.isEmpty()) {
                item {
                    CelestialCard(contentPadding = 28.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HistoryEdu,
                                contentDescription = null,
                                tint = PeriwinkleMist,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Your astral journal awaits",
                                style = MaterialTheme.typography.titleLarge,
                                color = AlabasterStarlight
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Complete a tarot reading or reveal a daily horoscope to begin building your exportable archive.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMoonGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(rows, key = { it.key }) { row ->
                    when (row) {
                        is HistoryRow.TarotRow -> {
                            val r = row.doc
                            CelestialCard(onClick = { activeReading = r }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "TAROT • ${r.spreadTitle.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagnePearl
                                    )
                                    Text(
                                        text = CelestialCalendar.formatReadableDate(r.createdAt?.toDate()?.time ?: 0L),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedMoonGray
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = r.summaryHeadline.ifBlank { r.intention },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AlabasterStarlight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = r.drawnCards.joinToString(" • ") { it.cardName },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PeriwinkleMist,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = when (r.paymentSource) {
                                        "weekly_sub" -> "Weekly Subscriber Credit"
                                        "ad_unlock_1" -> "Unlocked with 1 Ad"
                                        "ad_unlock_2" -> "Unlocked with 2 Ads"
                                        else -> "${r.cardCount} cards • ${r.intention}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (r.paymentSource == "weekly_sub" || r.paymentSource == "ad_unlock_1" || r.paymentSource == "ad_unlock_2") AuroraMint else MutedMoonGray
                                )
                            }
                        }
                        is HistoryRow.HoroscopeRowItem -> {
                            val h = row.doc
                            CelestialCard(onClick = { activeHoroscope = h }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PeriwinkleMist, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "HOROSCOPE • ${h.zodiacSign}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PeriwinkleMist
                                        )
                                    }
                                    Text(
                                        text = h.dateKey,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedMoonGray
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = h.headline,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AlabasterStarlight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = h.overview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedMoonGray,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    activeReading?.let { doc ->
        ReadingDetailDialog(
            reading = doc,
            onDismiss = { activeReading = null },
            onShare = { onShareReading(doc) },
            onExportPdf = { onExportReadingPdf(doc) },
            onDelete = {
                onDeleteReading(doc.id)
                activeReading = null
            }
        )
    }

    activeHoroscope?.let { doc ->
        HoroscopeDetailDialog(
            horoscope = doc,
            onDismiss = { activeHoroscope = null },
            onShare = { onShareHoroscope(doc) },
            onExportPdf = { onExportHoroscopePdf(doc) },
            onDelete = {
                onDeleteHoroscope(doc.id)
                activeHoroscope = null
            }
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MidnightSlate.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, SilverHairline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = AlabasterStarlight,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedMoonGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
