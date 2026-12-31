package com.example.viewmodel

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.billing.PLAY_BILLING_MODE_LIVE
import com.example.data.billing.PLAY_BILLING_MODE_SANDBOX
import com.example.data.billing.PlayBillingManager
import com.example.data.billing.PlayBillingStatus
import com.example.data.billing.PlayPurchaseEvent
import com.example.data.billing.PreparedPlayCheckout
import com.example.data.billing.PRODUCT_MONTHLY_SUB
import com.example.data.firebase.FirestoreRepository
import com.example.data.model.HoroscopeDoc
import com.example.data.model.PaymentReceiptDoc
import com.example.data.model.ReadingIntention
import com.example.data.model.TarotReadingDoc
import com.example.data.model.TarotSpread
import com.example.data.model.UserProfileDoc
import com.example.data.model.ZodiacSign
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

enum class CheckoutKind {
    SINGLE_READING,
    MONTHLY_SUBSCRIPTION
}

data class ActiveCheckoutRequest(
    val kind: CheckoutKind,
    val spread: TarotSpread? = null,
    val intention: ReadingIntention? = null,
    val question: String = "",
    val prepared: PreparedPlayCheckout? = null,
    val isPreparing: Boolean = false,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
)

data class UnlockedReadingLaunch(
    val spread: TarotSpread,
    val intention: ReadingIntention,
    val question: String,
    val paymentSource: String
)

class AstralViewModel(
    private val uid: String,
    private val displayName: String,
    private val email: String,
    private val firestoreRepository: FirestoreRepository,
    private val billingManager: PlayBillingManager
) : ViewModel() {

    val billingStatus: StateFlow<PlayBillingStatus> = billingManager.status

    private val _unlockedReadingEvents = MutableSharedFlow<UnlockedReadingLaunch>(extraBufferCapacity = 4)
    val unlockedReadingEvents: SharedFlow<UnlockedReadingLaunch> = _unlockedReadingEvents.asSharedFlow()

    val profileState: StateFlow<DataUiState<UserProfileDoc?>> =
        firestoreRepository.observeUserProfile(uid)
            .map<UserProfileDoc?, DataUiState<UserProfileDoc?>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(DataUiState.Error(rootError.message ?: "Unable to load profile."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val readingsState: StateFlow<DataUiState<List<TarotReadingDoc>>> =
        firestoreRepository.observeReadings(uid)
            .map<List<TarotReadingDoc>, DataUiState<List<TarotReadingDoc>>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(DataUiState.Error(rootError.message ?: "Unable to load reading history."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val horoscopesState: StateFlow<DataUiState<List<HoroscopeDoc>>> =
        firestoreRepository.observeHoroscopes(uid)
            .map<List<HoroscopeDoc>, DataUiState<List<HoroscopeDoc>>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(DataUiState.Error(rootError.message ?: "Unable to load horoscope history."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val paymentsState: StateFlow<DataUiState<List<PaymentReceiptDoc>>> =
        firestoreRepository.observePayments(uid)
            .map<List<PaymentReceiptDoc>, DataUiState<List<PaymentReceiptDoc>>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(DataUiState.Error(rootError.message ?: "Unable to load payment receipts."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    private val _checkoutRequest = MutableStateFlow<ActiveCheckoutRequest?>(null)
    val checkoutRequest: StateFlow<ActiveCheckoutRequest?> = _checkoutRequest.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isManagingSubscription = MutableStateFlow(false)
    val isManagingSubscription: StateFlow<Boolean> = _isManagingSubscription.asStateFlow()

    init {
        viewModelScope.launch {
            firestoreRepository.ensureUserProfile(displayName, email)
                .onFailure { _snackbarMessage.value = "Could not initialize profile: ${it.localizedMessage}" }
        }
        viewModelScope.launch {
            billingManager.purchaseEvents.collect { event ->
                when (event) {
                    is PlayPurchaseEvent.Completed -> {
                        completeCheckout(
                            referenceId = event.orderId,
                            paymentMode = event.paymentMode,
                            productId = event.productId,
                            purchaseToken = event.purchaseToken
                        )
                    }
                    is PlayPurchaseEvent.Pending -> {
                        _checkoutRequest.value = _checkoutRequest.value?.copy(isProcessing = false)
                        _snackbarMessage.value = "Payment pending approval in Google Play. Access unlocks once completed."
                    }
                    is PlayPurchaseEvent.Canceled -> {
                        _checkoutRequest.value = _checkoutRequest.value?.copy(isProcessing = false)
                    }
                    is PlayPurchaseEvent.Failed -> {
                        _checkoutRequest.value = _checkoutRequest.value?.copy(
                            isProcessing = false,
                            errorMessage = event.message
                        )
                    }
                }
            }
        }
    }

    override fun onCleared() {
        billingManager.release()
        super.onCleared()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun updateZodiacSign(sign: ZodiacSign) {
        viewModelScope.launch {
            firestoreRepository.updateZodiacSign(sign)
                .onSuccess { _snackbarMessage.value = "Zodiac sign set to ${sign.displayName}." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to update zodiac sign." }
        }
    }

    fun updateBirthDate(isoDate: String) {
        val derivedSign = ZodiacSign.fromIsoBirthDate(isoDate) ?: ZodiacSign.LIBRA
        viewModelScope.launch {
            firestoreRepository.updateBirthDate(isoDate, derivedSign)
                .onSuccess {
                    val readable = com.example.data.model.CelestialCalendar.formatIsoBirthDateReadable(isoDate)
                    _snackbarMessage.value = "Birthdate saved ($readable) • ${derivedSign.displayName}."
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to save birthdate." }
        }
    }

    fun openSingleReadingCheckout(spread: TarotSpread, intention: ReadingIntention, question: String) {
        billingManager.connectAndQueryProducts()
        val prepared = billingManager.prepareSpreadCheckout(spread)
        _checkoutRequest.value = ActiveCheckoutRequest(
            kind = CheckoutKind.SINGLE_READING,
            spread = spread,
            intention = intention,
            question = question,
            prepared = prepared,
            isPreparing = false
        )
    }

    fun openSubscriptionCheckout(
        pendingSpread: TarotSpread? = null,
        pendingIntention: ReadingIntention? = null,
        pendingQuestion: String = ""
    ) {
        billingManager.connectAndQueryProducts()
        val prepared = billingManager.prepareSubscriptionCheckout()
        _checkoutRequest.value = ActiveCheckoutRequest(
            kind = CheckoutKind.MONTHLY_SUBSCRIPTION,
            spread = pendingSpread,
            intention = pendingIntention,
            question = pendingQuestion,
            prepared = prepared,
            isPreparing = false
        )
    }

    fun launchLivePlayPurchase(activity: Activity, prepared: PreparedPlayCheckout.LiveProduct) {
        _checkoutRequest.value = _checkoutRequest.value?.copy(isProcessing = true, errorMessage = null)
        billingManager.launchPurchaseFlow(activity, prepared)
            .onFailure { err ->
                _checkoutRequest.value = _checkoutRequest.value?.copy(
                    isProcessing = false,
                    errorMessage = err.localizedMessage ?: "Unable to launch Google Play checkout."
                )
            }
    }

    fun dismissCheckout() {
        _checkoutRequest.value = null
    }

    fun completeCheckout(
        referenceId: String,
        paymentMode: String,
        productId: String? = null,
        purchaseToken: String? = null
    ) {
        val current = _checkoutRequest.value ?: return
        _checkoutRequest.value = current.copy(isProcessing = true, errorMessage = null)
        viewModelScope.launch {
            when (current.kind) {
                CheckoutKind.SINGLE_READING -> {
                    val spread = current.spread
                    val intention = current.intention
                    if (spread != null && intention != null) {
                        firestoreRepository.recordSingleReadingPurchase(
                            spreadTitle = spread.title,
                            amountCents = spread.priceCents.toLong(),
                            paymentMode = paymentMode,
                            referenceId = referenceId,
                            consumeImmediately = true
                        ).onSuccess {
                            _checkoutRequest.value = null
                            _snackbarMessage.value = "Google Play payment confirmed (${spread.formattedPrice}). Entering your reading."
                            _unlockedReadingEvents.tryEmit(
                                UnlockedReadingLaunch(spread, intention, current.question, spread.paymentSourceKey)
                            )
                        }.onFailure { err ->
                            _checkoutRequest.value = current.copy(
                                isProcessing = false,
                                errorMessage = err.localizedMessage ?: "Failed to record purchase."
                            )
                        }
                    } else {
                        _checkoutRequest.value = null
                    }
                }
                CheckoutKind.MONTHLY_SUBSCRIPTION -> {
                    val launchWeeklyNow = current.spread != null &&
                        current.intention != null &&
                        current.spread.weeklySubEligible
                    firestoreRepository.activateMonthlySubscription(
                        paymentMode = paymentMode,
                        referenceId = referenceId,
                        playProductId = productId ?: PRODUCT_MONTHLY_SUB,
                        playPurchaseToken = purchaseToken,
                        consumeWeeklyImmediately = launchWeeklyNow
                    ).onSuccess {
                        _checkoutRequest.value = null
                        _snackbarMessage.value = "Welcome to Astral Horizon Membership ($14.99/mo)."
                        if (launchWeeklyNow && current.spread != null && current.intention != null) {
                            _unlockedReadingEvents.tryEmit(
                                UnlockedReadingLaunch(current.spread, current.intention, current.question, "weekly_sub")
                            )
                        }
                    }.onFailure { err ->
                        _checkoutRequest.value = current.copy(
                            isProcessing = false,
                            errorMessage = err.localizedMessage ?: "Failed to activate subscription."
                        )
                    }
                }
            }
        }
    }

    fun consumeExistingEntitlement(
        profile: UserProfileDoc,
        useWeeklySub: Boolean,
        onAllowed: (String) -> Unit
    ) {
        viewModelScope.launch {
            firestoreRepository.consumeEntitlementForReading(useWeeklySub, profile)
                .onSuccess { source -> onAllowed(source) }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not apply reading credit." }
        }
    }

    fun manageLivePlaySubscription(context: Context, profile: UserProfileDoc) {
        val opened = billingManager.openPlaySubscriptionCenter(
            context,
            profile.playProductId ?: PRODUCT_MONTHLY_SUB
        )
        if (!opened) {
            _snackbarMessage.value = "Open Google Play Store > Payments & subscriptions to manage this plan."
        }
    }

    fun cancelSubscription(profile: UserProfileDoc, context: Context) {
        val isLivePlayToken = !profile.playPurchaseToken.isNullOrBlank() &&
            !profile.playPurchaseToken.startsWith("sandbox_token_")
        if (isLivePlayToken) {
            manageLivePlaySubscription(context, profile)
            return
        }
        _isManagingSubscription.value = true
        viewModelScope.launch {
            val ref = "can_test_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            firestoreRepository.cancelSubscriptionAtPeriodEnd(PLAY_BILLING_MODE_SANDBOX, ref)
                .onSuccess {
                    _snackbarMessage.value = "Membership set to end at close of current period."
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to update membership." }
            _isManagingSubscription.value = false
        }
    }

    fun resumeSubscription(profile: UserProfileDoc, context: Context) {
        val isLivePlayToken = !profile.playPurchaseToken.isNullOrBlank() &&
            !profile.playPurchaseToken.startsWith("sandbox_token_")
        if (isLivePlayToken) {
            manageLivePlaySubscription(context, profile)
            return
        }
        _isManagingSubscription.value = true
        viewModelScope.launch {
            val ref = "res_test_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            firestoreRepository.resumeSubscription(PLAY_BILLING_MODE_SANDBOX, ref)
                .onSuccess { _snackbarMessage.value = "Membership renewal resumed." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to resume membership." }
            _isManagingSubscription.value = false
        }
    }

    fun restorePurchases() {
        _isManagingSubscription.value = true
        billingManager.restorePurchases { result ->
            viewModelScope.launch {
                result.onSuccess { restored ->
                    val token = restored.activeSubscriptionToken
                    if (!token.isNullOrBlank()) {
                        firestoreRepository.activateMonthlySubscription(
                            paymentMode = PLAY_BILLING_MODE_LIVE,
                            referenceId = restored.activeSubscriptionOrderId ?: "restore_${UUID.randomUUID().toString().take(10)}",
                            playProductId = restored.activeSubscriptionProductId ?: PRODUCT_MONTHLY_SUB,
                            playPurchaseToken = token,
                            consumeWeeklyImmediately = false
                        ).onSuccess {
                            _snackbarMessage.value = "Google Play subscription restored."
                        }.onFailure {
                            _snackbarMessage.value = it.localizedMessage ?: "Failed to sync restored membership."
                        }
                    } else if (restored.unconsumedSingleCredits.isNotEmpty()) {
                        _snackbarMessage.value = "Found ${restored.unconsumedSingleCredits.size} unconsumed Play purchase(s)."
                    } else {
                        _snackbarMessage.value = "No active Google Play purchases found to restore."
                    }
                }.onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Unable to restore purchases right now."
                }
                _isManagingSubscription.value = false
            }
        }
    }

    fun deleteReading(readingId: String) {
        viewModelScope.launch {
            firestoreRepository.deleteReading(readingId)
                .onSuccess { _snackbarMessage.value = "Reading removed from archive." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to delete reading." }
        }
    }

    fun deleteHoroscope(horoscopeId: String) {
        viewModelScope.launch {
            firestoreRepository.deleteHoroscope(horoscopeId)
                .onSuccess { _snackbarMessage.value = "Horoscope entry removed." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Failed to delete horoscope." }
        }
    }
}
