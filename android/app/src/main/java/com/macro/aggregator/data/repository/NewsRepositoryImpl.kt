package com.macro.aggregator.data.repository

import com.macro.aggregator.data.local.dao.NewsDao
import com.macro.aggregator.data.local.entity.RoomNewsArticle
import com.macro.aggregator.data.network.ApiService
import com.macro.aggregator.domain.model.NewsArticle
import com.macro.aggregator.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val newsDao: NewsDao
) : NewsRepository {

    override fun getNews(sentiment: String?): Flow<List<NewsArticle>> {
        return newsDao.getNewsFlow().map { list ->
            var filtered = list
            if (sentiment != null) {
                filtered = filtered.filter { it.sentiment?.lowercase() == sentiment.lowercase() }
            }
            filtered.map { n ->
                NewsArticle(
                    id = n.id,
                    title = n.title,
                    content = n.content,
                    source = n.source,
                    url = n.url,
                    publishedAt = n.publishedAt,
                    sentiment = n.sentiment,
                    sentimentScore = n.sentimentScore,
                    summary = n.summary,
                    isBookmarked = n.isBookmarked
                )
            }
        }
    }

    override suspend fun refreshNews(): Result<Unit> = runCatching {
        val networkList = apiService.getNews()
        val roomList = networkList.map { n ->
            RoomNewsArticle(
                id = n.id,
                title = n.title,
                content = n.content,
                source = n.source,
                url = n.url,
                publishedAt = n.publishedAt,
                sentiment = n.sentiment,
                sentimentScore = n.sentimentScore,
                summary = n.summary,
                isBookmarked = false,
                createdAt = n.createdAt
            )
        }
        newsDao.insertNews(roomList)
    }

    override suspend fun triggerScrape(): Result<String> = runCatching {
        val res = apiService.triggerNewsScrape()
        res.taskId
    }

    override fun getBookmarkedNews(): Flow<List<NewsArticle>> {
        return newsDao.getBookmarkedNewsFlow().map { list ->
            list.map { n ->
                NewsArticle(
                    id = n.id,
                    title = n.title,
                    content = n.content,
                    source = n.source,
                    url = n.url,
                    publishedAt = n.publishedAt,
                    sentiment = n.sentiment,
                    sentimentScore = n.sentimentScore,
                    summary = n.summary,
                    isBookmarked = true
                )
            }
        }
    }

    override suspend fun toggleBookmark(articleId: String, isBookmarked: Boolean): Result<Unit> = runCatching {
        newsDao.updateBookmark(articleId, isBookmarked)
    }
}
