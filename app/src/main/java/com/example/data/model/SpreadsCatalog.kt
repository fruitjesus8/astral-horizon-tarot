package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

object TarotDeckCatalog {
    val allCards: List<TarotCard> = MajorArcanaCatalog.cards + MinorArcanaCatalog.cards

    fun findById(id: String): TarotCard? = allCards.firstOrNull { it.id == id }
}

object SpreadsCatalog {
    val spreads: List<TarotSpread> = listOf(
        TarotSpread(
            id = "one_card_insight",
            title = "One Card Spread",
            subtitle = "Single Daily Focus • Watch 1 Ad",
            description = "Draw one Rider-Waite card for clear, immediate focus today. Unlock this spread free by viewing 1 short ad.",
            cardCount = 1,
            requiresAdWall = true,
            adUnlockCount = 1,
            positions = listOf(
                SpreadPosition(0, "Daily Focus", "The core message illuminating your day right now.")
            )
        ),
        TarotSpread(
            id = "celestial_triad",
            title = "Celestial Triad",
            subtitle = "Past • Present • Future",
            description = "A swift 3-card daily arc illuminating what lingers, what lives now, and where momentum bends.",
            cardCount = 3,
            priceCents = 199,
            productId = "spread_celestial_triad",
            positions = listOf(
                SpreadPosition(0, "Echoes", "The subtle influence carrying forward from recent days."),
                SpreadPosition(1, "Zenith", "The core energy standing brightly in today's center."),
                SpreadPosition(2, "Horizon", "The emerging current unfolding just ahead.")
            )
        ),
        TarotSpread(
            id = "lunar_crossroads",
            title = "Lunar Crossroads",
            subtitle = "Situation • Challenge • Guidance",
            description = "Designed for moments of decision, revealing the friction beneath the surface and the quiet way through.",
            cardCount = 3,
            priceCents = 299,
            productId = "spread_lunar_crossroads",
            positions = listOf(
                SpreadPosition(0, "Situation", "The honest shape of the moment you are facing."),
                SpreadPosition(1, "Challenge", "The tension or blind spot asking for awareness."),
                SpreadPosition(2, "Guidance", "The wisest posture or next step forward.")
            )
        ),
        TarotSpread(
            id = "hearts_constellation",
            title = "Heart's Constellation",
            subtitle = "4-Card Relational Mirror",
            description = "Illuminates bonds, emotional reciprocity, unseen dynamics, and potential across any connection.",
            cardCount = 4,
            priceCents = 349,
            productId = "spread_hearts_constellation",
            positions = listOf(
                SpreadPosition(0, "Your Light", "What your heart brings into the shared space."),
                SpreadPosition(1, "Mirror", "The energy reflected back to you right now."),
                SpreadPosition(2, "Undercurrent", "The subtle thread shaping how you relate."),
                SpreadPosition(3, "Potential", "Where honest harmony can grow next.")
            )
        ),
        TarotSpread(
            id = "horizon_alignment",
            title = "Horizon Alignment",
            subtitle = "5-Card Purpose Map",
            description = "Aligns ambition, hidden strengths, obstacles, aligned action, and the breakthrough waiting beyond.",
            cardCount = 5,
            priceCents = 499,
            productId = "spread_horizon_alignment",
            positions = listOf(
                SpreadPosition(0, "Ambition", "The calling or intention anchoring this chapter."),
                SpreadPosition(1, "Hidden Asset", "A quiet gift already working in your favor."),
                SpreadPosition(2, "Obstacle", "What asks to be released or reshaped."),
                SpreadPosition(3, "Aligned Action", "The practical move to take next."),
                SpreadPosition(4, "Breakthrough", "The fruit of steady commitment.")
            )
        ),
        TarotSpread(
            id = "starlight_compass",
            title = "Starlight Compass",
            subtitle = "6-Card Signature Deep Dive",
            description = "Our complete six-point compass exploring energy, shadows, emotion, craft, obstacle, and destination.",
            cardCount = 6,
            priceCents = 699,
            productId = "spread_starlight_compass",
            positions = listOf(
                SpreadPosition(0, "Core Energy", "The dominant archetype surrounding you now."),
                SpreadPosition(1, "Hidden Influence", "What stirs quietly beneath conscious view."),
                SpreadPosition(2, "Emotional Current", "The true weather inside your heart."),
                SpreadPosition(3, "Practical Path", "Grounded guidance for work and daily craft."),
                SpreadPosition(4, "Challenge", "The test refining your wisdom this week."),
                SpreadPosition(5, "Outcome", "The horizon forming as you integrate these lessons.")
            )
        ),
        TarotSpread(
            id = "solar_return_snapshot",
            title = "Solar Return Snapshot",
            subtitle = "6-Card Weekly Subscriber Spread",
            description = "Charts your rhythm from dawn through nightfall with allies, cautions, and twilight integration. Included once per week starting the moment you subscribe ($14.99/mo).",
            cardCount = 6,
            subscriptionOnly = true,
            weeklySubEligible = true,
            positions = listOf(
                SpreadPosition(0, "Morning Spark", "The fresh tone opening your day."),
                SpreadPosition(1, "Midday Shift", "How momentum pivots by noon."),
                SpreadPosition(2, "Evening Lesson", "What lingers for reflection at dusk."),
                SpreadPosition(3, "Ally", "Where quiet support or grace appears."),
                SpreadPosition(4, "Caution", "What asks for gentle discernment."),
                SpreadPosition(5, "Night Wisdom", "The insight to carry into sleep.")
            )
        )
    )

    val paidProductIds: List<String> = spreads.mapNotNull { it.productId.takeIf(String::isNotBlank) }

    fun findById(id: String): TarotSpread = spreads.firstOrNull { it.id == id } ?: spreads.first()
}

object CelestialCalendar {
    data class MoonInfo(val phaseName: String, val symbol: String, val illuminationPct: Int)

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun formatReadableDate(epochMs: Long): String {
        if (epochMs <= 0L) return "—"
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.US)
        return sdf.format(Date(epochMs))
    }

    fun formatIsoBirthDateReadable(iso: String): String {
        if (iso.isBlank()) return "Not set"
        return runCatching {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val out = SimpleDateFormat("MMMM d, yyyy", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(iso) ?: return@runCatching iso
            out.format(date)
        }.getOrDefault(iso)
    }

    fun epochUtcToIsoBirthDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(epochMs))
    }

    fun formatShortDateTime(epochMs: Long): String {
        if (epochMs <= 0L) return "Just now"
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.US)
        return sdf.format(Date(epochMs))
    }

    fun currentMoonPhase(epochMs: Long = System.currentTimeMillis()): MoonInfo {
        val synodicDays = 29.53058867
        // Reference new moon: Jan 6, 2000 18:14 UTC
        val refEpochMs = 947182440000L
        val daysSince = (epochMs - refEpochMs) / 86_400_000.0
        val phase = ((daysSince / synodicDays) - floor(daysSince / synodicDays))
        val illum = ((1.0 - kotlin.math.cos(phase * 2.0 * Math.PI)) * 50.0).toInt().coerceIn(0, 100)
        return when {
            phase < 0.0625 || phase >= 0.9375 -> MoonInfo("New Moon", "🌑", illum)
            phase < 0.1875 -> MoonInfo("Waxing Crescent", "🌒", illum)
            phase < 0.3125 -> MoonInfo("First Quarter", "🌓", illum)
            phase < 0.4375 -> MoonInfo("Waxing Gibbous", "🌔", illum)
            phase < 0.5625 -> MoonInfo("Full Moon", "🌕", illum)
            phase < 0.6875 -> MoonInfo("Waning Gibbous", "🌖", illum)
            phase < 0.8125 -> MoonInfo("Last Quarter", "🌗", illum)
            else -> MoonInfo("Waning Crescent", "🌘", illum)
        }
    }

    fun currentYearMonthUtc(): String {
        val sdf = SimpleDateFormat("MMMM d, yyyy", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }
        return sdf.format(Date())
    }
}
