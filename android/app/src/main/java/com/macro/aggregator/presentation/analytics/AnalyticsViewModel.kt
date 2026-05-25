package com.macro.aggregator.presentation.analytics

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class HeatmapCell(
    val base: String,
    val quote: String,
    val volatilityScore: Float // 0 to 100
)

data class InflationHistoryPoint(
    val date: String,
    val usRate: Float,
    val euRate: Float,
    val ukRate: Float
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor() : ViewModel() {

    private val _selectedTimeframe = MutableStateFlow("1M")
    val selectedTimeframe = _selectedTimeframe.asStateFlow()

    // Mock data structures matching professional finance sheets
    val usInflationHistory = listOf(3.5f, 3.4f, 3.2f, 3.1f, 3.2f, 3.0f, 2.9f, 3.2f, 3.4f, 3.3f, 3.2f, 3.1f)
    val euInflationHistory = listOf(2.8f, 2.7f, 2.6f, 2.4f, 2.4f, 2.2f, 2.0f, 2.1f, 2.3f, 2.4f, 2.5f, 2.4f)
    val ukInflationHistory = listOf(4.2f, 4.0f, 3.8f, 3.6f, 3.8f, 3.4f, 3.2f, 3.5f, 3.7f, 3.8f, 3.9f, 3.8f)

    val interestRateComparisons = listOf(
        Pair("US", 5.50f),
        Pair("EU", 4.50f),
        Pair("UK", 5.25f),
        Pair("CA", 5.00f),
        Pair("AU", 4.35f),
        Pair("JP", 0.10f)
    )

    val currencyVolatilityMatrix = listOf(
        HeatmapCell("EUR", "USD", 42f),
        HeatmapCell("GBP", "USD", 54f),
        HeatmapCell("USD", "JPY", 88f),
        HeatmapCell("AUD", "USD", 62f),
        HeatmapCell("USD", "CAD", 31f),
        HeatmapCell("NZD", "USD", 48f),
        HeatmapCell("EUR", "GBP", 25f),
        HeatmapCell("EUR", "JPY", 76f),
        HeatmapCell("GBP", "JPY", 82f)
    )

    fun selectTimeframe(timeframe: String) {
        _selectedTimeframe.value = timeframe
    }
}
