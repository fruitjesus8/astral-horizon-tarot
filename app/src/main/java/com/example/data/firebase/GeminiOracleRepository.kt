package com.example.data.firebase

import android.util.Log
import com.example.data.model.CelestialCalendar
import com.example.data.model.DrawnCardState
import com.example.data.model.HoroscopeDoc
import com.example.data.model.ReadingIntention
import com.example.data.model.SpreadSummaryResult
import com.example.data.model.TarotSpread
import com.example.data.model.ZodiacSign
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiOracleRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiOracleRepository {

    private val spreadSummarySchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Poetic 3 to 7 word title summarizing the reading"),
            "overallTheme" to Schema.string(description = "Cohesive 2 to 3 sentence synthesis of the entire spread"),
            "cardInterplay" to Schema.string(description = "2 to 3 sentences explaining how the drawn cards reinforce or contrast each other"),
            "positionInsights" to Schema.array(
                items = Schema.string(),
                description = "One concise 1-sentence insight per drawn card prefixed with its position label"
            ),
            "dailyGuidance" to Schema.string(description = "Grounded, actionable 2-sentence reflection or intention for today")
        )
    )

    private val horoscopeSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Serene 3 to 6 word daily horoscope headline"),
            "overview" to Schema.string(description = "Thoughtful 3-sentence cosmic overview for today"),
            "loveInsight" to Schema.string(description = "2-sentence guidance on love, connection, and relationships"),
            "careerInsight" to Schema.string(description = "2-sentence guidance on work, craft, and purpose"),
            "wellnessInsight" to Schema.string(description = "2-sentence guidance on rest, intuition, and emotional balance"),
            "luckyElement" to Schema.string(description = "Single elemental word such as Water, Air, Fire, Earth, or Silver"),
            "luckyNumber" to Schema.integer(description = "Positive auspicious number between 1 and 99"),
            "mantra" to Schema.string(description = "Short calming daily affirmation sentence")
        )
    )

    private val systemTone = content {
        text(
            "You are the poetic, grounded editorial voice of Astral Horizon Tarot, inspired by classic Rider-Waite symbolism and serene astronomical observation. Write warmly, clearly, and reflectively without fear-mongering, medical/financial guarantees, or clichés. Always obey the requested JSON schema precisely."
        )
    }

    private fun buildJsonConfig(schema: Schema, level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primarySummaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildJsonConfig(spreadSummarySchema, ThinkingLevel.LOW),
            systemInstruction = systemTone
        )
    }

    private val fallbackSummaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildJsonConfig(spreadSummarySchema, ThinkingLevel.MINIMAL),
            systemInstruction = systemTone
        )
    }

    private val primaryHoroscopeModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildJsonConfig(horoscopeSchema, ThinkingLevel.LOW),
            systemInstruction = systemTone
        )
    }

    private val fallbackHoroscopeModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildJsonConfig(horoscopeSchema, ThinkingLevel.MINIMAL),
            systemInstruction = systemTone
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun synthesizeSpreadSummary(
        spread: TarotSpread,
        intention: ReadingIntention,
        question: String,
        drawnCards: List<DrawnCardState>,
        onProgress: (String) -> Unit = {}
    ): Result<SpreadSummaryResult> {
        return try {
            val moon = CelestialCalendar.currentMoonPhase()
            val cardsBlock = drawnCards.joinToString("\n") { drawn ->
                val orientation = if (drawn.reversed) "REVERSED" else "UPRIGHT"
                "- ${drawn.position.label} (${drawn.position.prompt}): ${drawn.card.name} [${drawn.card.numeral}, ${drawn.card.suit.label}, $orientation] — Keywords: ${drawn.activeKeywords}. Meaning: ${drawn.activeMeaning}"
            }
            val prompt = buildString {
                appendLine("Spread: ${spread.title} (${spread.cardCount} cards — ${spread.subtitle})")
                appendLine("Moon Phase: ${moon.phaseName} (${moon.illuminationPct}% illuminated)")
                appendLine("Chosen Focus Intention: ${intention.label}")
                if (question.isNotBlank()) {
                    appendLine("Seeker Question: ${question.trim()}")
                }
                appendLine("Drawn Rider-Waite Cards:")
                appendLine(cardsBlock)
                appendLine()
                appendLine("Synthesize the whole spread meaningfully, honoring reversed cards and echoing how the cards weave together.")
            }

            val jsonText = runWithFallback(primarySummaryModel, fallbackSummaryModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onProgress(buffer.toString())
                    }
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Oracle returned an empty reading summary."))
            }

            val json = JSONObject(jsonText)
            val insightsArray = json.optJSONArray("positionInsights")
            val insights = if (insightsArray != null) {
                (0 until insightsArray.length()).mapNotNull { idx ->
                    insightsArray.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }

            Result.success(
                SpreadSummaryResult(
                    headline = json.optString("headline", "${spread.title} Reading").trim(),
                    overallTheme = json.optString("overallTheme").trim(),
                    cardInterplay = json.optString("cardInterplay").trim(),
                    positionInsights = insights,
                    dailyGuidance = json.optString("dailyGuidance").trim()
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Spread synthesis timed out", e)
            Result.failure(Exception("Reading synthesis timed out. Please tap Retry to try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Spread synthesis failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateDailyHoroscope(
        sign: ZodiacSign,
        dateKey: String,
        birthDate: String = "",
        onProgress: (String) -> Unit = {}
    ): Result<HoroscopeDoc> {
        return try {
            val moon = CelestialCalendar.currentMoonPhase()
            val birthContext = if (birthDate.isNotBlank()) {
                "Subscriber Birthdate: $birthDate (factor in exact solar degree, decan, and any cusp nuances for deeper accuracy without echoing private personal data unnecessarily)"
            } else {
                "Birthdate: Not provided (use general ${sign.displayName} transit context)"
            }
            val prompt = """
                Date: $dateKey
                Zodiac Sign: ${sign.displayName} (${sign.dateRange}, Element: ${sign.element})
                $birthContext
                Current Moon Phase: ${moon.phaseName} (${moon.illuminationPct}% illuminated)
                Craft a serene, specific daily horoscope tailored for ${sign.displayName} under this moon phase.
            """.trimIndent()

            val jsonText = runWithFallback(primaryHoroscopeModel, fallbackHoroscopeModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onProgress(buffer.toString())
                    }
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Daily horoscope returned empty content."))
            }

            val json = JSONObject(jsonText)
            Result.success(
                HoroscopeDoc(
                    dateKey = dateKey,
                    zodiacSign = sign.name,
                    moonPhase = moon.phaseName,
                    headline = json.optString("headline", "${sign.displayName} Under ${moon.phaseName}").trim(),
                    overview = json.optString("overview").trim(),
                    loveInsight = json.optString("loveInsight").trim(),
                    careerInsight = json.optString("careerInsight").trim(),
                    wellnessInsight = json.optString("wellnessInsight").trim(),
                    luckyElement = json.optString("luckyElement", sign.element).trim(),
                    luckyNumber = json.optInt("luckyNumber", 7).coerceIn(1, 99).toLong(),
                    mantra = json.optString("mantra").trim()
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Horoscope generation timed out", e)
            Result.failure(Exception("Horoscope generation timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Horoscope generation failed", e)
            Result.failure(e)
        }
    }
}
