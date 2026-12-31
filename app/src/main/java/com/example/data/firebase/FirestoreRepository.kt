package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.DrawnCardState
import com.example.data.model.HoroscopeDoc
import com.example.data.model.PaymentReceiptDoc
import com.example.data.model.ReadingIntention
import com.example.data.model.SpreadSummaryResult
import com.example.data.model.SubscriptionStatus
import com.example.data.model.TarotReadingDoc
import com.example.data.model.TarotSpread
import com.example.data.model.UserProfileDoc
import com.example.data.model.ZodiacSign
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(uid: String): Flow<UserProfileDoc?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            userDocRef(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeReadings(uid: String): Flow<List<TarotReadingDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/readings"
        emitAll(
            userDocRef(uid).collection("readings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TarotReadingDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHoroscopes(uid: String): Flow<List<HoroscopeDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/horoscopes"
        emitAll(
            userDocRef(uid).collection("horoscopes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(90)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HoroscopeDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePayments(uid: String): Flow<List<PaymentReceiptDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/payments"
        emitAll(
            userDocRef(uid).collection("payments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PaymentReceiptDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Astral Seeker" }.take(100)
                val safeEmail = email.trim().take(200)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "zodiacSign" to ZodiacSign.LIBRA.name,
                    "birthDate" to "",
                    "subscriptionStatus" to SubscriptionStatus.FREE.wireValue,
                    "subscriptionPlanId" to "",
                    "singleCredits" to 0L,
                    "weeklySixSpreadUsed" to 0L,
                    "weeklyResetEpochMs" to 0L,
                    "renewalEpochMs" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateZodiacSign(sign: ZodiacSign): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "zodiacSign" to sign.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBirthDate(isoDate: String, derivedSign: ZodiacSign): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = userDocRef(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "birthDate" to isoDate.trim().take(10),
                    "zodiacSign" to derivedSign.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordSingleReadingPurchase(
        spreadTitle: String,
        amountCents: Long,
        paymentMode: String,
        referenceId: String,
        consumeImmediately: Boolean = true
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = userDocRef(uid)
            val payRef = userRef.collection("payments").document("pay_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            docPath = userRef.path
            val batch = db.batch()
            val userUpdates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!consumeImmediately) {
                userUpdates["singleCredits"] = FieldValue.increment(1L)
            }
            batch.update(userRef, userUpdates)
            batch.set(
                payRef,
                mapOf(
                    "userId" to uid,
                    "itemType" to "single_reading",
                    "description" to "$spreadTitle Reading".take(160),
                    "amountCents" to amountCents.coerceAtLeast(0L),
                    "currency" to "USD",
                    "status" to "succeeded",
                    "paymentMode" to paymentMode,
                    "referenceId" to referenceId.take(128),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun consumeEntitlementForReading(
        useWeeklySub: Boolean,
        profile: UserProfileDoc
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = userDocRef(uid)
            docPath = userRef.path
            val now = System.currentTimeMillis()
            if (useWeeklySub) {
                val nextReset = if (now >= profile.weeklyResetEpochMs) {
                    now + 7L * 24L * 60L * 60L * 1000L
                } else {
                    profile.weeklyResetEpochMs
                }
                userRef.update(
                    mapOf(
                        "weeklySixSpreadUsed" to 1L,
                        "weeklyResetEpochMs" to nextReset,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success("weekly_sub")
            } else {
                val nextCredits = (profile.singleCredits - 1L).coerceAtLeast(0L)
                userRef.update(
                    mapOf(
                        "singleCredits" to nextCredits,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success("credit")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun activateMonthlySubscription(
        paymentMode: String,
        referenceId: String,
        playProductId: String? = null,
        playPurchaseToken: String? = null,
        consumeWeeklyImmediately: Boolean = false
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = userDocRef(uid)
            val payRef = userRef.collection("payments").document("sub_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            docPath = userRef.path
            val now = System.currentTimeMillis()
            val updates = mutableMapOf<String, Any?>(
                "subscriptionStatus" to SubscriptionStatus.ACTIVE.wireValue,
                "subscriptionPlanId" to "monthly_1499",
                "weeklySixSpreadUsed" to if (consumeWeeklyImmediately) 1L else 0L,
                "weeklyResetEpochMs" to (now + 7L * 24L * 60L * 60L * 1000L),
                "renewalEpochMs" to (now + 30L * 24L * 60L * 60L * 1000L),
                "playProductId" to playProductId?.take(128),
                "playPurchaseToken" to playPurchaseToken?.take(512),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val batch = db.batch()
            batch.update(userRef, updates)
            batch.set(
                payRef,
                mapOf(
                    "userId" to uid,
                    "itemType" to "monthly_subscription",
                    "description" to "Astral Horizon Monthly Membership ($14.99/mo)",
                    "amountCents" to 1499L,
                    "currency" to "USD",
                    "status" to "succeeded",
                    "paymentMode" to paymentMode,
                    "referenceId" to referenceId.take(128),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelSubscriptionAtPeriodEnd(
        paymentMode: String,
        referenceId: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = userDocRef(uid)
            val payRef = userRef.collection("payments").document("can_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            docPath = userRef.path
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "subscriptionStatus" to SubscriptionStatus.CANCELED_AT_PERIOD_END.wireValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                payRef,
                mapOf(
                    "userId" to uid,
                    "itemType" to "subscription_canceled",
                    "description" to "Membership scheduled to end at billing period close",
                    "amountCents" to 0L,
                    "currency" to "USD",
                    "status" to "canceled",
                    "paymentMode" to paymentMode,
                    "referenceId" to referenceId.take(128),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resumeSubscription(
        paymentMode: String,
        referenceId: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = userDocRef(uid)
            val payRef = userRef.collection("payments").document("res_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            docPath = userRef.path
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "subscriptionStatus" to SubscriptionStatus.ACTIVE.wireValue,
                    "subscriptionPlanId" to "monthly_1499",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                payRef,
                mapOf(
                    "userId" to uid,
                    "itemType" to "subscription_resumed",
                    "description" to "Astral Horizon Membership auto-renewal resumed",
                    "amountCents" to 0L,
                    "currency" to "USD",
                    "status" to "active",
                    "paymentMode" to paymentMode,
                    "referenceId" to referenceId.take(128),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveTarotReading(
        spread: TarotSpread,
        intention: ReadingIntention,
        question: String,
        paymentSource: String,
        drawnCards: List<DrawnCardState>,
        summary: SpreadSummaryResult
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/readings"
        return try {
            val uid = requireUserId()
            val docId = "rd_${UUID.randomUUID().toString().replace("-", "").take(18)}"
            val docRef = userDocRef(uid).collection("readings").document(docId)
            docPath = docRef.path
            val safeSource = when (paymentSource) {
                "ad_unlock_1", "ad_unlock_2", "single_199", "single_299", "single_349",
                "single_499", "single_699", "single_paid", "weekly_sub", "credit" -> paymentSource
                else -> "single_paid"
            }
            val cardsPayload = drawnCards.take(6).map { drawn ->
                mapOf(
                    "cardId" to drawn.card.id,
                    "cardName" to drawn.card.name,
                    "arcana" to if (drawn.card.isMajor) "Major Arcana" else "Minor Arcana",
                    "suit" to drawn.card.suit.label,
                    "numeral" to drawn.card.numeral,
                    "positionLabel" to drawn.position.label,
                    "reversed" to drawn.reversed,
                    "keywords" to drawn.activeKeywords,
                    "meaning" to drawn.activeMeaning
                )
            }
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "spreadId" to spread.id.take(64),
                "spreadTitle" to spread.title.take(80),
                "cardCount" to drawnCards.size.coerceIn(1, 6).toLong(),
                "intention" to intention.label.take(80),
                "question" to question.trim().takeIf { it.isNotEmpty() }?.take(400),
                "paymentSource" to safeSource,
                "drawnCards" to cardsPayload,
                "summaryHeadline" to summary.headline.take(200),
                "summaryTheme" to summary.overallTheme.take(2500),
                "summaryInterplay" to summary.cardInterplay.take(2500),
                "summaryGuidance" to summary.dailyGuidance.take(2000),
                "positionInsights" to summary.positionInsights.take(6).map { it.take(500) },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReading(readingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/readings/$readingId"
        return try {
            val uid = requireUserId()
            require(readingId.isNotBlank())
            val docRef = userDocRef(uid).collection("readings").document(readingId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveHoroscope(entry: HoroscopeDoc): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/horoscopes"
        return try {
            val uid = requireUserId()
            val docId = "${entry.dateKey}_${entry.zodiacSign}"
            val docRef = userDocRef(uid).collection("horoscopes").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "moonPhase" to entry.moonPhase.take(60),
                        "headline" to entry.headline.take(200),
                        "overview" to entry.overview.take(2500),
                        "loveInsight" to entry.loveInsight.take(1200),
                        "careerInsight" to entry.careerInsight.take(1200),
                        "wellnessInsight" to entry.wellnessInsight.take(1200),
                        "luckyElement" to entry.luckyElement.take(40),
                        "luckyNumber" to entry.luckyNumber.coerceIn(0L, 999L),
                        "mantra" to entry.mantra.take(350),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to entry.dateKey.take(10),
                        "zodiacSign" to entry.zodiacSign,
                        "moonPhase" to entry.moonPhase.take(60),
                        "headline" to entry.headline.take(200),
                        "overview" to entry.overview.take(2500),
                        "loveInsight" to entry.loveInsight.take(1200),
                        "careerInsight" to entry.careerInsight.take(1200),
                        "wellnessInsight" to entry.wellnessInsight.take(1200),
                        "luckyElement" to entry.luckyElement.take(40),
                        "luckyNumber" to entry.luckyNumber.coerceIn(0L, 999L),
                        "mantra" to entry.mantra.take(350),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHoroscope(horoscopeId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/horoscopes/$horoscopeId"
        return try {
            val uid = requireUserId()
            require(horoscopeId.isNotBlank())
            val docRef = userDocRef(uid).collection("horoscopes").document(horoscopeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
