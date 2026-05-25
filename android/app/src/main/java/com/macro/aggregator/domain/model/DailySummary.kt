package com.macro.aggregator.domain.model

data class DailySummary(
    val id: String,
    val summaryDate: String,
    val shortSummary: String,
    val detailedSummary: String,
    val marketImpact: String,
    val keyTakeaways: List<String>
)
