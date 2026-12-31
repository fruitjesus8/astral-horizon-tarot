package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirestoreRepository
import com.example.data.firebase.GeminiOracleRepository
import com.example.data.model.DrawnCardState
import com.example.data.model.ReadingIntention
import com.example.data.model.SpreadSummaryResult
import com.example.data.model.TarotCard
import com.example.data.model.TarotDeckCatalog
import com.example.data.model.TarotSpread
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface SummaryUiState {
    data object Idle : SummaryUiState
    data class Streaming(val partialText: String) : SummaryUiState
    data class Ready(val summary: SpreadSummaryResult, val savedReadingId: String?) : SummaryUiState
    data class Error(val message: String) : SummaryUiState
}

data class ReadingSessionUiState(
    val spread: TarotSpread,
    val intention: ReadingIntention,
    val question: String,
    val paymentSource: String,
    val lockedUntilPaid: Boolean = false,
    val isFinalGateOpen: Boolean = false,
    val pendingRevealSlotIndex: Int? = null,
    val shuffleSeed: Int = 0,
    val deckOrder: List<TarotCard> = emptyList(),
    val drawnCards: List<DrawnCardState> = emptyList(),
    val isShuffling: Boolean = false,
    val summaryState: SummaryUiState = SummaryUiState.Idle,
    val focusedCardIndex: Int? = null
) {
    val allCardsDrawn: Boolean get() = drawnCards.size == spread.cardCount
    val unflippedCount: Int get() = drawnCards.count { !it.flipped }
    val allCardsFlipped: Boolean get() = allCardsDrawn && drawnCards.all { it.flipped }
    val nextPositionIndex: Int get() = drawnCards.size
    val awaitingFinalUnlock: Boolean
        get() = lockedUntilPaid && allCardsDrawn && unflippedCount == 1

    fun isLockedFinalCard(slotIndex: Int): Boolean {
        val card = drawnCards.getOrNull(slotIndex) ?: return false
        return awaitingFinalUnlock && !card.flipped
    }
}

class ReadingRitualViewModel(
    private val oracleRepository: GeminiOracleRepository = GeminiOracleRepository()
) : ViewModel() {

    private var firestoreRepository: FirestoreRepository? = null

    private val _session = MutableStateFlow<ReadingSessionUiState?>(null)
    val session: StateFlow<ReadingSessionUiState?> = _session.asStateFlow()

    fun attachFirestoreRepository(repo: FirestoreRepository?) {
        firestoreRepository = repo
    }

    fun startSession(
        spread: TarotSpread,
        intention: ReadingIntention,
        question: String,
        paymentSource: String,
        lockedUntilPaid: Boolean = false
    ) {
        val shuffled = TarotDeckCatalog.allCards.shuffled(Random(System.nanoTime()))
        _session.value = ReadingSessionUiState(
            spread = spread,
            intention = intention,
            question = question,
            paymentSource = paymentSource,
            lockedUntilPaid = lockedUntilPaid,
            shuffleSeed = 1,
            deckOrder = shuffled
        )
    }

    fun clearSession() {
        _session.value = null
    }

    fun shuffleDeck() {
        val current = _session.value ?: return
        if (current.allCardsDrawn) return
        val drawnIds = current.drawnCards.map { it.card.id }.toSet()
        val remaining = TarotDeckCatalog.allCards
            .filterNot { it.id in drawnIds }
            .shuffled(Random(System.nanoTime()))
        _session.value = current.copy(
            shuffleSeed = current.shuffleSeed + 1,
            deckOrder = remaining,
            isShuffling = true
        )
        viewModelScope.launch {
            kotlinx.coroutines.delay(550L)
            _session.value = _session.value?.copy(isShuffling = false)
        }
    }

    fun drawCardAt(deckIndex: Int) {
        val current = _session.value ?: return
        if (current.allCardsDrawn || current.deckOrder.isEmpty()) return
        val safeIndex = deckIndex.coerceIn(0, current.deckOrder.lastIndex)
        val picked = current.deckOrder[safeIndex]
        val remainingDeck = current.deckOrder.toMutableList().apply { removeAt(safeIndex) }
        val position = current.spread.positions[current.nextPositionIndex]
        val reversed = Random.nextFloat() < 0.28f
        val newDrawn = current.drawnCards + DrawnCardState(
            position = position,
            card = picked,
            reversed = reversed,
            flipped = false
        )
        _session.value = current.copy(
            deckOrder = remainingDeck,
            drawnCards = newDrawn
        )
    }

    fun flipCardAt(slotIndex: Int) {
        val current = _session.value ?: return
        if (slotIndex !in current.drawnCards.indices) return
        val target = current.drawnCards[slotIndex]
        if (target.flipped) {
            _session.value = current.copy(focusedCardIndex = slotIndex)
            return
        }
        // Pause before revealing the last remaining card when unpaid/unauthenticated
        if (current.lockedUntilPaid && current.allCardsDrawn && current.unflippedCount == 1) {
            _session.value = current.copy(
                isFinalGateOpen = true,
                pendingRevealSlotIndex = slotIndex
            )
            return
        }
        val updated = current.drawnCards.mapIndexed { idx, state ->
            if (idx == slotIndex) state.copy(flipped = true) else state
        }
        val nextState = current.copy(
            drawnCards = updated,
            focusedCardIndex = slotIndex
        )
        _session.value = nextState
        if (!nextState.lockedUntilPaid && nextState.allCardsFlipped && nextState.summaryState is SummaryUiState.Idle) {
            synthesizeWholeSpread()
        }
    }

    fun revealAllRemaining() {
        val current = _session.value ?: return
        if (!current.allCardsDrawn) return
        if (current.lockedUntilPaid) {
            val unflippedIndices = current.drawnCards.indices.filter { !current.drawnCards[it].flipped }
            if (unflippedIndices.isEmpty()) return
            val keepLockedIndex = unflippedIndices.last()
            val updated = current.drawnCards.mapIndexed { idx, state ->
                if (idx == keepLockedIndex) state else state.copy(flipped = true)
            }
            _session.value = current.copy(
                drawnCards = updated,
                isFinalGateOpen = true,
                pendingRevealSlotIndex = keepLockedIndex
            )
            return
        }
        val updated = current.drawnCards.map { it.copy(flipped = true) }
        _session.value = current.copy(drawnCards = updated)
        if (current.summaryState is SummaryUiState.Idle) {
            synthesizeWholeSpread()
        }
    }

    fun openFinalGate(slotIndex: Int? = null) {
        val current = _session.value ?: return
        val fallbackIndex = slotIndex
            ?: current.drawnCards.indexOfFirst { !it.flipped }.takeIf { it >= 0 }
        _session.value = current.copy(
            isFinalGateOpen = true,
            pendingRevealSlotIndex = fallbackIndex
        )
    }

    fun dismissFinalGate() {
        _session.value = _session.value?.copy(isFinalGateOpen = false)
    }

    fun unlockAndRevealFinalCard(paymentSource: String) {
        val current = _session.value ?: return
        val revealIdx = current.pendingRevealSlotIndex?.takeIf { it in current.drawnCards.indices }
            ?: current.drawnCards.indexOfFirst { !it.flipped }.takeIf { it >= 0 }
        val updated = current.drawnCards.map { it.copy(flipped = true) }
        val nextState = current.copy(
            paymentSource = paymentSource,
            lockedUntilPaid = false,
            isFinalGateOpen = false,
            pendingRevealSlotIndex = null,
            drawnCards = updated,
            focusedCardIndex = revealIdx
        )
        _session.value = nextState
        if (nextState.allCardsFlipped && nextState.summaryState is SummaryUiState.Idle) {
            synthesizeWholeSpread()
        }
    }

    fun dismissFocusedCard() {
        _session.value = _session.value?.copy(focusedCardIndex = null)
    }

    fun synthesizeWholeSpread() {
        val current = _session.value ?: return
        if (!current.allCardsFlipped || current.lockedUntilPaid) return
        _session.value = current.copy(summaryState = SummaryUiState.Streaming(""))
        viewModelScope.launch {
            val result = oracleRepository.synthesizeSpreadSummary(
                spread = current.spread,
                intention = current.intention,
                question = current.question,
                drawnCards = current.drawnCards,
                onProgress = { partial ->
                    _session.value = _session.value?.copy(
                        summaryState = SummaryUiState.Streaming(partial)
                    )
                }
            )
            result.onSuccess { summary ->
                val repo = firestoreRepository
                val savedId = if (repo != null) {
                    repo.saveTarotReading(
                        spread = current.spread,
                        intention = current.intention,
                        question = current.question,
                        paymentSource = current.paymentSource,
                        drawnCards = current.drawnCards,
                        summary = summary
                    ).getOrNull()
                } else null

                _session.value = _session.value?.copy(
                    summaryState = SummaryUiState.Ready(summary, savedId)
                )
            }.onFailure { err ->
                _session.value = _session.value?.copy(
                    summaryState = SummaryUiState.Error(
                        err.localizedMessage ?: "Unable to synthesize spread right now."
                    )
                )
            }
        }
    }
}
