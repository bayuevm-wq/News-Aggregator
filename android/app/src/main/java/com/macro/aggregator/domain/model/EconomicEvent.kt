package com.macro.aggregator.domain.model

data class EconomicEvent(
    val id: String,
    val title: String,
    val currency: String,
    val eventTime: String,
    val forecast: String?,
    val previous: String?,
    val actual: String?,
    val impactLevel: String, // LOW, MEDIUM, HIGH, CRITICAL
    val category: String?,
    val centralBank: String?,
    val sector: String?,
    val assetClass: String?,
    val sourceUrl: String?,
    val country: Country,
    val createdAt: String
)
