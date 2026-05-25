package com.macro.aggregator.presentation.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.macro.aggregator.domain.model.EconomicEvent
import com.macro.aggregator.domain.usecase.GetEconomicEventsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getEconomicEventsUseCase: GetEconomicEventsUseCase
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate = _selectedDate.asStateFlow()

    // Active filters
    private val _selectedCountries = MutableStateFlow(setOf("US", "EU", "GB", "JP", "ALL"))
    val selectedCountries = _selectedCountries.asStateFlow()

    private val _selectedImpacts = MutableStateFlow(setOf("LOW", "MEDIUM", "HIGH", "CRITICAL"))
    val selectedImpacts = _selectedImpacts.asStateFlow()

    private val _scrapeStatusMessage = MutableStateFlow<String?>(null)
    val scrapeStatusMessage = _scrapeStatusMessage.asStateFlow()

    // Week Dates selection listing (Today +- 3 days)
    val weekDates: List<LocalDate> = (0..6).map { LocalDate.now().minusDays(3).plusDays(it.toLong()) }

    // Combine flows to compute filtered economic events
    val filteredEvents: StateFlow<List<EconomicEvent>> = getEconomicEventsUseCase()
        .combine(_searchQuery) { events, query -> Pair(events, query) }
        .combine(_selectedCountries) { pair, countries -> Triple(pair.first, pair.second, countries) }
        .combine(_selectedImpacts) { triple, impacts ->
            val (events, query, countries) = triple
            events.filter { event ->
                // Date match (checking eventTime prefix as date like YYYY-MM-DD or checking LocalDate)
                val dateStr = event.eventTime.split("T").firstOrNull() ?: ""
                val selectedStr = _selectedDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
                val matchesDate = dateStr == selectedStr || dateStr.isBlank() // allow blank dates for mock

                // Country match
                val matchesCountry = countries.contains("ALL") || countries.contains(event.country.code.uppercase()) || countries.contains(event.currency.uppercase())

                // Impact match
                val matchesImpact = impacts.contains(event.impactLevel.uppercase())

                // Query match
                val matchesQuery = query.isBlank() ||
                        event.title.contains(query, ignoreCase = true) ||
                        (event.category?.contains(query, ignoreCase = true) == true) ||
                        (event.centralBank?.contains(query, ignoreCase = true) == true)

                matchesDate && matchesCountry && matchesImpact && matchesQuery
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshEvents()
    }

    fun refreshEvents() {
        viewModelScope.launch {
            _isRefreshing.value = true
            getEconomicEventsUseCase.refresh()
            _isRefreshing.value = false
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleCountry(countryCode: String) {
        val current = _selectedCountries.value.toMutableSet()
        if (countryCode == "ALL") {
            if (current.contains("ALL")) {
                current.clear()
            } else {
                current.addAll(listOf("US", "EU", "GB", "JP", "ALL"))
            }
        } else {
            current.remove("ALL")
            if (current.contains(countryCode)) {
                current.remove(countryCode)
            } else {
                current.add(countryCode)
            }
            if (current.containsAll(listOf("US", "EU", "GB", "JP"))) {
                current.add("ALL")
            }
        }
        _selectedCountries.value = current
    }

    fun toggleImpact(impact: String) {
        val current = _selectedImpacts.value.toMutableSet()
        if (current.contains(impact)) {
            current.remove(impact)
        } else {
            current.add(impact)
        }
        _selectedImpacts.value = current
    }

    fun triggerScrape() {
        viewModelScope.launch {
            _scrapeStatusMessage.value = "Triggering background scrapers..."
            val result = getEconomicEventsUseCase.triggerScrape()
            result.onSuccess {
                _scrapeStatusMessage.value = "Scrapers completed! Refreshing local cache..."
                getEconomicEventsUseCase.refresh()
            }.onFailure {
                _scrapeStatusMessage.value = "Scrapers run failed (server down/offline): ${it.localizedMessage}"
            }
            delay(3000)
            _scrapeStatusMessage.value = null
        }
    }
}
