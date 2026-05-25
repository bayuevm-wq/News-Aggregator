package com.macro.aggregator.data.repository

import com.macro.aggregator.data.network.ApiService
import com.macro.aggregator.domain.model.DailySummary
import com.macro.aggregator.domain.repository.SummaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : SummaryRepository {

    override fun getDailySummary(dateStr: String?): Flow<DailySummary?> = flow {
        try {
            val net = apiService.getDailySummary(dateStr)
            val dom = DailySummary(
                id = net.id,
                summaryDate = net.summaryDate,
                shortSummary = net.shortSummary,
                detailedSummary = net.detailedSummary,
                marketImpact = net.marketImpact,
                keyTakeaways = net.structuredJson?.keyTakeaways ?: emptyList()
            )
            emit(dom)
        } catch (e: Exception) {
            emit(null)
        }
    }

    override suspend fun refreshSummary(dateStr: String?): Result<Unit> = runCatching {
        // Direct remote fetch handled inline in flow
    }
}
