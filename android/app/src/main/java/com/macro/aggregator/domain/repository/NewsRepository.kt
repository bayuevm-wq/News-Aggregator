package com.macro.aggregator.domain.repository

import com.macro.aggregator.domain.model.NewsArticle
import kotlinx.coroutines.flow.Flow

interface NewsRepository {
    fun getNews(sentiment: String?): Flow<List<NewsArticle>>
    suspend fun refreshNews(): Result<Unit>
    suspend fun triggerScrape(): Result<String>
    fun getBookmarkedNews(): Flow<List<NewsArticle>>
    suspend fun toggleBookmark(articleId: String, isBookmarked: Boolean): Result<Unit>
}
