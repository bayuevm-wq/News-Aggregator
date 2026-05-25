package com.macro.aggregator.domain.model

data class NewsArticle(
    val id: String,
    val title: String,
    val content: String,
    val source: String,
    val url: String,
    val publishedAt: String,
    val sentiment: String?,
    val sentimentScore: Double?,
    val summary: String?,
    val isBookmarked: Boolean = false
)
