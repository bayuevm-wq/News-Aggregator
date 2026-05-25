package com.macro.aggregator.data.repository

import com.macro.aggregator.data.local.dao.EventDao
import com.macro.aggregator.data.local.entity.RoomEconomicEvent
import com.macro.aggregator.data.network.ApiService
import com.macro.aggregator.domain.model.Country
import com.macro.aggregator.domain.model.EconomicEvent
import com.macro.aggregator.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val eventDao: EventDao
) : EventRepository {

    override fun getEvents(country: String?, impactLevel: String?): Flow<List<EconomicEvent>> {
        return eventDao.getEventsFlow().map { list ->
            var filtered = list
            if (country != null) {
                filtered = filtered.filter { it.countryCode.uppercase() == country.uppercase() }
            }
            if (impactLevel != null) {
                filtered = filtered.filter { it.impactLevel.uppercase() == impactLevel.uppercase() }
            }
            filtered.map { e ->
                EconomicEvent(
                    id = e.id,
                    title = e.title,
                    currency = e.currency,
                    eventTime = e.eventTime,
                    forecast = e.forecast,
                    previous = e.previous,
                    actual = e.actual,
                    impactLevel = e.impactLevel,
                    category = e.category,
                    centralBank = e.centralBank,
                    sector = e.sector,
                    assetClass = e.assetClass,
                    sourceUrl = e.sourceUrl,
                    country = Country(e.countryId, e.countryName, e.countryCode, e.countryCurrency),
                    createdAt = e.createdAt
                )
            }
        }
    }

    override suspend fun refreshEvents(): Result<Unit> = runCatching {
        val networkList = apiService.getEvents()
        val roomList = networkList.map { n ->
            RoomEconomicEvent(
                id = n.id,
                title = n.title,
                currency = n.currency,
                eventTime = n.eventTime,
                forecast = n.forecast,
                previous = n.previous,
                actual = n.actual,
                impactLevel = n.impactLevel,
                category = n.category,
                centralBank = n.centralBank,
                sector = n.sector,
                assetClass = n.assetClass,
                sourceUrl = n.sourceUrl,
                countryId = n.country.id,
                countryName = n.country.name,
                countryCode = n.country.code,
                countryCurrency = n.country.currency,
                createdAt = n.createdAt
            )
        }
        eventDao.insertEvents(roomList)
    }

    override suspend fun triggerScrape(): Result<String> = runCatching {
        val res = apiService.triggerEventScrape()
        res.taskId
    }
}
