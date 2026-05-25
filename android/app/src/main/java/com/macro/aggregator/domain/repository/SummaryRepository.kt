package com.macro.aggregator.domain.repository

import com.macro.aggregator.domain.model.DailySummary
import kotlinx.coroutines.flow.Flow

interface SummaryRepository {
    fun getDailySummary(dateStr: String?): Flow<DailySummary?>
    suspend fun refreshSummary(dateStr: String?): Result<Unit>
}
