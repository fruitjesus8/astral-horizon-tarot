package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirestoreRepository
import com.example.data.firebase.GeminiOracleRepository
import com.example.data.model.CelestialCalendar
import com.example.data.model.HoroscopeDoc
import com.example.data.model.ZodiacSign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HoroscopeGenState {
    data object Idle : HoroscopeGenState
    data object Loading : HoroscopeGenState
    data class Ready(val entry: HoroscopeDoc) : HoroscopeGenState
    data class Error(val message: String) : HoroscopeGenState
}

class HoroscopeViewModel(
    private val firestoreRepository: FirestoreRepository,
    private val oracleRepository: GeminiOracleRepository = GeminiOracleRepository()
) : ViewModel() {

    private val _genState = MutableStateFlow<HoroscopeGenState>(HoroscopeGenState.Idle)
    val genState: StateFlow<HoroscopeGenState> = _genState.asStateFlow()

    fun syncForSign(
        sign: ZodiacSign,
        savedHoroscopes: List<HoroscopeDoc>,
        hasAccess: Boolean
    ) {
        if (!hasAccess) {
            _genState.value = HoroscopeGenState.Idle
            return
        }
        val today = CelestialCalendar.todayDateKey()
        val cached = savedHoroscopes.firstOrNull {
            it.dateKey == today && it.zodiacSign.equals(sign.name, ignoreCase = true)
        }
        if (cached != null) {
            _genState.value = HoroscopeGenState.Ready(cached)
        } else if (_genState.value !is HoroscopeGenState.Loading) {
            _genState.value = HoroscopeGenState.Idle
        }
    }

    fun generateTodayHoroscope(
        sign: ZodiacSign,
        forceRefresh: Boolean = false,
        savedHoroscopes: List<HoroscopeDoc> = emptyList(),
        birthDate: String = ""
    ) {
        val today = CelestialCalendar.todayDateKey()
        if (!forceRefresh) {
            val cached = savedHoroscopes.firstOrNull {
                it.dateKey == today && it.zodiacSign.equals(sign.name, ignoreCase = true)
            }
            if (cached != null) {
                _genState.value = HoroscopeGenState.Ready(cached)
                return
            }
        }
        _genState.value = HoroscopeGenState.Loading
        viewModelScope.launch {
            oracleRepository.generateDailyHoroscope(sign, today, birthDate)
                .onSuccess { entry ->
                    firestoreRepository.saveHoroscope(entry)
                    _genState.value = HoroscopeGenState.Ready(entry)
                }
                .onFailure { err ->
                    _genState.value = HoroscopeGenState.Error(
                        err.localizedMessage ?: "Failed to generate today's horoscope."
                    )
                }
        }
    }
}
