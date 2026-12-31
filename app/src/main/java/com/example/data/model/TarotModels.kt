package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ZodiacSign(
    val displayName: String,
    val symbol: String,
    val dateRange: String,
    val element: String
) {
    ARIES("Aries", "♈", "Mar 21 – Apr 19", "Fire"),
    TAURUS("Taurus", "♉", "Apr 20 – May 20", "Earth"),
    GEMINI("Gemini", "♊", "May 21 – Jun 20", "Air"),
    CANCER("Cancer", "♋", "Jun 21 – Jul 22", "Water"),
    LEO("Leo", "♌", "Jul 23 – Aug 22", "Fire"),
    VIRGO("Virgo", "♍", "Aug 23 – Sep 22", "Earth"),
    LIBRA("Libra", "♎", "Sep 23 – Oct 22", "Air"),
    SCORPIO("Scorpio", "♏", "Oct 23 – Nov 21", "Water"),
    SAGITTARIUS("Sagittarius", "♐", "Nov 22 – Dec 21", "Fire"),
    CAPRICORN("Capricorn", "♑", "Dec 22 – Jan 19", "Earth"),
    AQUARIUS("Aquarius", "♒", "Jan 20 – Feb 18", "Air"),
    PISCES("Pisces", "♓", "Feb 19 – Mar 20", "Water");

    companion object {
        fun fromRaw(raw: String?): ZodiacSign =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: LIBRA

        fun fromBirthDate(month: Int, day: Int): ZodiacSign = when {
            (month == 3 && day >= 21) || (month == 4 && day <= 19) -> ARIES
            (month == 4 && day >= 20) || (month == 5 && day <= 20) -> TAURUS
            (month == 5 && day >= 21) || (month == 6 && day <= 20) -> GEMINI
            (month == 6 && day >= 21) || (month == 7 && day <= 22) -> CANCER
            (month == 7 && day >= 23) || (month == 8 && day <= 22) -> LEO
            (month == 8 && day >= 23) || (month == 9 && day <= 22) -> VIRGO
            (month == 9 && day >= 23) || (month == 10 && day <= 22) -> LIBRA
            (month == 10 && day >= 23) || (month == 11 && day <= 21) -> SCORPIO
            (month == 11 && day >= 22) || (month == 12 && day <= 21) -> SAGITTARIUS
            (month == 12 && day >= 22) || (month == 1 && day <= 19) -> CAPRICORN
            (month == 1 && day >= 20) || (month == 2 && day <= 18) -> AQUARIUS
            else -> PISCES
        }

        fun fromIsoBirthDate(iso: String?): ZodiacSign? {
            if (iso.isNullOrBlank() || iso.length != 10) return null
            val parts = iso.split("-")
            if (parts.size != 3) return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            if (month !in 1..12 || day !in 1..31) return null
            return fromBirthDate(month, day)
        }
    }
}

enum class TarotSuit(val label: String, val element: String, val glyph: String) {
    MAJOR("Major Arcana", "Spirit", "✦"),
    WANDS("Wands", "Fire", "🜂"),
    CUPS("Cups", "Water", "🜄"),
    SWORDS("Swords", "Air", "🜁"),
    PENTACLES("Pentacles", "Earth", "🜃")
}

data class TarotCard(
    val id: String,
    val name: String,
    val numeral: String,
    val suit: TarotSuit,
    val element: String,
    val astrology: String,
    val uprightKeywords: String,
    val reversedKeywords: String,
    val uprightMeaning: String,
    val reversedMeaning: String,
    val symbolism: String,
    val rankIndex: Int = 0,
    @DrawableRes val bundledArtRes: Int? = null
) {
    val isMajor: Boolean get() = suit == TarotSuit.MAJOR
}

data class SpreadPosition(
    val index: Int,
    val label: String,
    val prompt: String
)

data class TarotSpread(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val cardCount: Int,
    val positions: List<SpreadPosition>,
    val priceCents: Int = 0,
    val productId: String = "",
    val requiresAdWall: Boolean = false,
    val adUnlockCount: Int = 0,
    val subscriptionOnly: Boolean = false,
    val weeklySubEligible: Boolean = false
) {
    val formattedPrice: String
        get() = when {
            requiresAdWall -> if (adUnlockCount == 1) "Free • 1 Ad" else "Free • $adUnlockCount Ads"
            subscriptionOnly -> "$14.99/mo Plan"
            priceCents > 0 -> "$${String.format(java.util.Locale.US, "%.2f", priceCents / 100.0)}"
            else -> "Free"
        }

    val paymentSourceKey: String
        get() = when {
            requiresAdWall -> if (adUnlockCount == 1) "ad_unlock_1" else "ad_unlock_2"
            subscriptionOnly -> "weekly_sub"
            priceCents > 0 -> "single_$priceCents"
            else -> "single_paid"
        }
}

enum class ReadingIntention(val label: String, val subtitle: String) {
    DAILY_BALANCE("Daily Balance", "Center your energy for today"),
    LOVE_CONNECTION("Love & Connection", "Heart, bonds, and harmony"),
    CAREER_PURPOSE("Career & Purpose", "Calling, work, and momentum"),
    INNER_GROWTH("Inner Growth", "Shadow work and intuition"),
    FINANCIAL_CLARITY("Financial Clarity", "Abundance and grounded choices"),
    CREATIVE_SPARK("Creative Spark", "Inspiration and next ventures")
}

data class DrawnCardState(
    val position: SpreadPosition,
    val card: TarotCard,
    val reversed: Boolean,
    val flipped: Boolean = false
) {
    val activeKeywords: String get() = if (reversed) card.reversedKeywords else card.uprightKeywords
    val activeMeaning: String get() = if (reversed) card.reversedMeaning else card.uprightMeaning
}

data class SpreadSummaryResult(
    val headline: String = "",
    val overallTheme: String = "",
    val cardInterplay: String = "",
    val positionInsights: List<String> = emptyList(),
    val dailyGuidance: String = ""
)

enum class SubscriptionStatus(val wireValue: String, val label: String) {
    FREE("free", "Free Seeker"),
    ACTIVE("active", "Astral Member"),
    CANCELED_AT_PERIOD_END("canceled_at_period_end", "Ending Soon");

    companion object {
        fun fromWire(raw: String?): SubscriptionStatus =
            entries.firstOrNull { it.wireValue == raw } ?: FREE
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Seeker",
    val email: String = "",
    val zodiacSign: String = ZodiacSign.LIBRA.name,
    val birthDate: String = "",
    val subscriptionStatus: String = SubscriptionStatus.FREE.wireValue,
    val subscriptionPlanId: String = "",
    val playProductId: String? = null,
    val playPurchaseToken: String? = null,
    val singleCredits: Long = 0L,
    val weeklySixSpreadUsed: Long = 0L,
    val weeklyResetEpochMs: Long = 0L,
    val renewalEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: SubscriptionStatus
        get() = SubscriptionStatus.fromWire(subscriptionStatus)

    val zodiacEnum: ZodiacSign
        get() = ZodiacSign.fromRaw(zodiacSign)

    val hasBirthDate: Boolean
        get() = birthDate.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))

    val hasActiveHoroscopeAccess: Boolean
        get() {
            val now = System.currentTimeMillis()
            return when (statusEnum) {
                SubscriptionStatus.ACTIVE -> true
                SubscriptionStatus.CANCELED_AT_PERIOD_END -> renewalEpochMs > now
                SubscriptionStatus.FREE -> false
            }
        }

    val hasWeeklySixSpreadCredit: Boolean
        get() {
            if (!hasActiveHoroscopeAccess) return false
            val now = System.currentTimeMillis()
            return if (now >= weeklyResetEpochMs) true else weeklySixSpreadUsed == 0L
        }
}

@Keep
@IgnoreExtraProperties
data class DrawnCardSnapshot(
    val cardId: String = "",
    val cardName: String = "",
    val arcana: String = "",
    val suit: String = "",
    val numeral: String = "",
    val positionLabel: String = "",
    val reversed: Boolean = false,
    val keywords: String = "",
    val meaning: String = ""
)

@Keep
@IgnoreExtraProperties
data class TarotReadingDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val spreadId: String = "",
    val spreadTitle: String = "",
    val cardCount: Long = 0L,
    val intention: String = "",
    val question: String? = null,
    val paymentSource: String = "single_299",
    val drawnCards: List<DrawnCardSnapshot> = emptyList(),
    val summaryHeadline: String = "",
    val summaryTheme: String = "",
    val summaryInterplay: String = "",
    val summaryGuidance: String = "",
    val positionInsights: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HoroscopeDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val zodiacSign: String = ZodiacSign.LIBRA.name,
    val moonPhase: String = "",
    val headline: String = "",
    val overview: String = "",
    val loveInsight: String = "",
    val careerInsight: String = "",
    val wellnessInsight: String = "",
    val luckyElement: String = "",
    val luckyNumber: Long = 7L,
    val mantra: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentReceiptDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "single_reading",
    val description: String = "",
    val amountCents: Long = 0L,
    val currency: String = "USD",
    val status: String = "succeeded",
    val paymentMode: String = "play_billing_sandbox",
    val referenceId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
