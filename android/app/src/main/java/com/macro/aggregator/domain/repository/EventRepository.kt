package com.macro.aggregator.domain.repository

import com.macro.aggregator.domain.model.EconomicEvent
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun getEvents(country: String?, impactLevel: String?): Flow<List<EconomicEvent>>
    suspend fun refreshEvents(): Result<Unit>
    suspend fun triggerScrape(): Result<String>
}
