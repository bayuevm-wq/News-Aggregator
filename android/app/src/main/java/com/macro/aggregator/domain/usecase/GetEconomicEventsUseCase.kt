package com.macro.aggregator.domain.usecase

import com.macro.aggregator.domain.model.EconomicEvent
import com.macro.aggregator.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEconomicEventsUseCase @Inject constructor(
    private val repository: EventRepository
) {
    operator fun invoke(country: String? = null, impactLevel: String? = null): Flow<List<EconomicEvent>> {
        return repository.getEvents(country, impactLevel)
    }

    suspend fun refresh(): Result<Unit> {
        return repository.refreshEvents()
    }
    
    suspend fun triggerScrape(): Result<String> {
        return repository.triggerScrape()
    }
}
