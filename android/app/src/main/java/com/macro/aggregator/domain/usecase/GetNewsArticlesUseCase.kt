package com.macro.aggregator.domain.usecase

import com.macro.aggregator.domain.model.NewsArticle
import com.macro.aggregator.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNewsArticlesUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    operator fun invoke(sentiment: String? = null): Flow<List<NewsArticle>> {
        return repository.getNews(sentiment)
    }

    suspend fun refresh(): Result<Unit> {
        return repository.refreshNews()
    }

    suspend fun triggerScrape(): Result<String> {
        return repository.triggerScrape()
    }

    fun getBookmarked(): Flow<List<NewsArticle>> {
        return repository.getBookmarkedNews()
    }


    suspend fun toggleBookmark(articleId: String, isBookmarked: Boolean): Result<Unit> {
        return repository.toggleBookmark(articleId, isBookmarked)
    }
}
