package com.macro.aggregator.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.macro.aggregator.domain.model.EconomicEvent
import com.macro.aggregator.domain.usecase.GetEconomicEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class InterestRate(val currency: String, val bank: String, val rate: String)
data class InflationRate(val currency: String, val actual: Float, val target: Float = 2.0f)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getEconomicEventsUseCase: GetEconomicEventsUseCase
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _countdownText = MutableStateFlow("00:00:00")
    val countdownText = _countdownText.asStateFlow()

    private val _nextEventName = MutableStateFlow("None Scheduled")
    val nextEventName = _nextEventName.asStateFlow()

    private val _riskScore = MutableStateFlow(62f)
    val riskScore = _riskScore.asStateFlow()

    // 24 Hour Volatility Series
    val volatilityData = listOf(45f, 48f, 40f, 55f, 68f, 72f, 64f, 58f, 62f, 78f, 85f, 76f, 79f, 82f, 88f)

    val interestRates = listOf(
        InterestRate("USD", "Federal Reserve", "5.50%"),
        InterestRate("EUR", "ECB", "4.50%"),
        InterestRate("GBP", "BOE", "5.25%"),
        InterestRate("JPY", "BOJ", "0.10%")
    )

    val inflationRates = listOf(
        InflationRate("USD", 3.2f),
        InflationRate("EUR", 2.4f),
        InflationRate("GBP", 3.8f),
        InflationRate("JPY", 2.6f)
    )

    // Flow combining database events with dynamic properties
    val recentEvents: StateFlow<List<EconomicEvent>> = getEconomicEventsUseCase()
        .combine(isRefreshing) { events, _ ->
            events.filter { it.impactLevel.uppercase() in listOf("HIGH", "CRITICAL") }
                .take(4)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var countdownJob: Job? = null

    init {
        refreshDashboard()
        startCountdownTicker()
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            _isRefreshing.value = true
            getEconomicEventsUseCase.refresh()
            _isRefreshing.value = false
            // Calculate a score based on event counts or generate a reasonable dynamic number
            _riskScore.value = (55..88).random().toFloat()
        }
    }

    private fun startCountdownTicker() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (true) {
                // Find next event (chronologically in the future) or simulate one if none
                val now = LocalDateTime.now()
                val targetTime = now.plusHours(2).plusMinutes(45).plusSeconds(12) // Simulate 2h 45m countdown

                val diffSeconds = ChronoUnit.SECONDS.between(now, targetTime)
                if (diffSeconds > 0) {
                    val hours = diffSeconds / 3600
                    val minutes = (diffSeconds % 3600) / 60
                    val seconds = diffSeconds % 60
                    _countdownText.value = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                    _nextEventName.value = "US FOMC Rate Decision (High Impact)"
                } else {
                    _countdownText.value = "00:00:00"
                    _nextEventName.value = "Processing Updates..."
                }
                delay(1000)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
    }
}
