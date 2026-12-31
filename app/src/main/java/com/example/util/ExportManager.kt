package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.model.CelestialCalendar
import com.example.data.model.HoroscopeDoc
import com.example.data.model.TarotReadingDoc
import org.json.JSONArray
import org.json.JSONObject

object ExportManager {

    fun formatReadingText(reading: TarotReadingDoc): String = buildString {
        appendLine("ASTRAL HORIZON TAROT — READING JOURNAL")
        appendLine("======================================")
        appendLine("Spread: ${reading.spreadTitle} (${reading.cardCount} cards)")
        appendLine("Date: ${CelestialCalendar.formatReadableDate(reading.createdAt?.toDate()?.time ?: 0L)}")
        appendLine("Intention: ${reading.intention}")
        if (!reading.question.isNullOrBlank()) {
            appendLine("Question: ${reading.question}")
        }
        appendLine()
        appendLine("DRAWN CARDS")
        appendLine("-----------")
        reading.drawnCards.forEachIndexed { idx, card ->
            val dir = if (card.reversed) "Reversed" else "Upright"
            appendLine("${idx + 1}. ${card.positionLabel}: ${card.cardName} (${card.numeral}, ${card.suit}, $dir)")
            appendLine("   Keywords: ${card.keywords}")
            appendLine("   Meaning: ${card.meaning}")
        }
        appendLine()
        appendLine("SYNTHESIS — ${reading.summaryHeadline}")
        appendLine("--------------------------------------")
        appendLine(reading.summaryTheme)
        if (reading.summaryInterplay.isNotBlank()) {
            appendLine()
            appendLine("Card Interplay: ${reading.summaryInterplay}")
        }
        if (reading.positionInsights.isNotEmpty()) {
            appendLine()
            appendLine("Position Insights:")
            reading.positionInsights.forEach { appendLine("• $it") }
        }
        if (reading.summaryGuidance.isNotBlank()) {
            appendLine()
            appendLine("Daily Guidance: ${reading.summaryGuidance}")
        }
    }

    fun formatHoroscopeText(horoscope: HoroscopeDoc): String = buildString {
        appendLine("ASTRAL HORIZON TAROT — DAILY HOROSCOPE")
        appendLine("======================================")
        appendLine("${horoscope.zodiacSign} • ${horoscope.dateKey} • ${horoscope.moonPhase}")
        appendLine()
        appendLine(horoscope.headline)
        appendLine(horoscope.overview)
        appendLine()
        appendLine("Love & Connection: ${horoscope.loveInsight}")
        appendLine("Career & Purpose: ${horoscope.careerInsight}")
        appendLine("Wellness & Intuition: ${horoscope.wellnessInsight}")
        appendLine("Lucky Element: ${horoscope.luckyElement} | Lucky Number: ${horoscope.luckyNumber}")
        appendLine("Mantra: \"${horoscope.mantra}\"")
    }

    fun formatFullArchiveText(
        readings: List<TarotReadingDoc>,
        horoscopes: List<HoroscopeDoc>
    ): String = buildString {
        appendLine("ASTRAL HORIZON TAROT — COMPLETE ARCHIVE")
        appendLine("Exported: ${CelestialCalendar.currentYearMonthUtc()}")
        appendLine("Tarot Readings: ${readings.size} | Daily Horoscopes: ${horoscopes.size}")
        appendLine()
        readings.forEach {
            appendLine(formatReadingText(it))
            appendLine()
        }
        horoscopes.forEach {
            appendLine(formatHoroscopeText(it))
            appendLine()
        }
    }

    fun buildArchiveJson(
        readings: List<TarotReadingDoc>,
        horoscopes: List<HoroscopeDoc>
    ): String {
        val root = JSONObject()
        root.put("app", "Astral Horizon Tarot")
        root.put("exportedAt", CelestialCalendar.todayDateKey())

        val readingsArr = JSONArray()
        readings.forEach { r ->
            val obj = JSONObject()
                .put("id", r.id)
                .put("spreadTitle", r.spreadTitle)
                .put("cardCount", r.cardCount)
                .put("intention", r.intention)
                .put("question", r.question ?: "")
                .put("paymentSource", r.paymentSource)
                .put("summaryHeadline", r.summaryHeadline)
                .put("summaryTheme", r.summaryTheme)
                .put("summaryInterplay", r.summaryInterplay)
                .put("summaryGuidance", r.summaryGuidance)
                .put("createdAtMs", r.createdAt?.toDate()?.time ?: 0L)
            val cardsArr = JSONArray()
            r.drawnCards.forEach { c ->
                cardsArr.put(
                    JSONObject()
                        .put("position", c.positionLabel)
                        .put("name", c.cardName)
                        .put("numeral", c.numeral)
                        .put("suit", c.suit)
                        .put("reversed", c.reversed)
                        .put("keywords", c.keywords)
                        .put("meaning", c.meaning)
                )
            }
            obj.put("drawnCards", cardsArr)
            readingsArr.put(obj)
        }
        root.put("readings", readingsArr)

        val horoscopesArr = JSONArray()
        horoscopes.forEach { h ->
            horoscopesArr.put(
                JSONObject()
                    .put("id", h.id)
                    .put("dateKey", h.dateKey)
                    .put("zodiacSign", h.zodiacSign)
                    .put("moonPhase", h.moonPhase)
                    .put("headline", h.headline)
                    .put("overview", h.overview)
                    .put("loveInsight", h.loveInsight)
                    .put("careerInsight", h.careerInsight)
                    .put("wellnessInsight", h.wellnessInsight)
                    .put("luckyElement", h.luckyElement)
                    .put("luckyNumber", h.luckyNumber)
                    .put("mantra", h.mantra)
            )
        }
        root.put("horoscopes", horoscopesArr)
        return root.toString(2)
    }

    fun buildArchiveCsv(
        readings: List<TarotReadingDoc>,
        horoscopes: List<HoroscopeDoc>
    ): String {
        fun esc(v: String): String = "\"${v.replace("\"", "\"\"")}\""
        return buildString {
            appendLine("Type,Date,Title_Or_Sign,Intention_Or_Moon,Headline,Summary_Or_Overview")
            readings.forEach { r ->
                val date = CelestialCalendar.formatReadableDate(r.createdAt?.toDate()?.time ?: 0L)
                appendLine(
                    listOf("Tarot", date, r.spreadTitle, r.intention, r.summaryHeadline, r.summaryTheme)
                        .joinToString(",") { esc(it) }
                )
            }
            horoscopes.forEach { h ->
                appendLine(
                    listOf("Horoscope", h.dateKey, h.zodiacSign, h.moonPhase, h.headline, h.overview)
                        .joinToString(",") { esc(it) }
                )
            }
        }
    }

    fun writePdfToUri(context: Context, uri: Uri, title: String, bodyText: String): Result<Unit> {
        return try {
            val doc = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 44
            val contentWidth = pageWidth - (margin * 2)

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0E1326")
                textSize = 18f
                isFakeBoldText = true
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E243B")
                textSize = 10.5f
            }
            val headerBgPaint = Paint().apply { color = Color.parseColor("#0E1326") }
            val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#DCE4F5")
                textSize = 11f
                isFakeBoldText = true
            }
            val rulePaint = Paint().apply {
                color = Color.parseColor("#9BB0E0")
                strokeWidth = 1f
            }

            val fullLayout = StaticLayout.Builder.obtain(
                bodyText, 0, bodyText.length, bodyPaint, contentWidth
            ).setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(3f, 1.15f)
                .build()

            var lineStart = 0
            var pageNum = 1
            while (lineStart < fullLayout.lineCount || pageNum == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.parseColor("#F8F9FD"))
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 54f, headerBgPaint)
                canvas.drawText("ASTRAL HORIZON TAROT  •  PAGE $pageNum", margin.toFloat(), 33f, headerTextPaint)

                var yOffset = 82f
                if (pageNum == 1) {
                    canvas.drawText(title.take(48), margin.toFloat(), yOffset, titlePaint)
                    yOffset += 12f
                    canvas.drawLine(margin.toFloat(), yOffset, (pageWidth - margin).toFloat(), yOffset, rulePaint)
                    yOffset += 18f
                }

                val maxBottom = pageHeight - 48f
                while (lineStart < fullLayout.lineCount) {
                    val lineTop = fullLayout.getLineTop(lineStart)
                    val lineBottom = fullLayout.getLineBottom(lineStart)
                    val lineHeight = (lineBottom - lineTop).toFloat()
                    if (yOffset + lineHeight > maxBottom) break
                    val startChar = fullLayout.getLineStart(lineStart)
                    val endChar = fullLayout.getLineEnd(lineStart)
                    val lineStr = bodyText.substring(startChar, endChar).trimEnd('\n')
                    canvas.drawText(lineStr, margin.toFloat(), yOffset - fullLayout.getLineAscent(lineStart), bodyPaint)
                    yOffset += lineHeight
                    lineStart++
                }

                doc.finishPage(page)
                if (lineStart >= fullLayout.lineCount) break
                pageNum++
            }

            context.contentResolver.openOutputStream(uri)?.use { out ->
                doc.writeTo(out)
            } ?: run {
                doc.close()
                return Result.failure(IllegalStateException("Could not open destination file for PDF export."))
            }
            doc.close()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun writeTextToUri(context: Context, uri: Uri, content: String): Result<Unit> {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
            } ?: return Result.failure(IllegalStateException("Could not open destination file."))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchShareSheet(context: Context, subject: String, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Reading"))
    }
}
