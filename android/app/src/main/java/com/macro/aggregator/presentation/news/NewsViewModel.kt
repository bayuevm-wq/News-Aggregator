package com.macro.aggregator.presentation.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.macro.aggregator.domain.model.DailySummary
import com.macro.aggregator.domain.model.NewsArticle
import com.macro.aggregator.domain.repository.SummaryRepository
import com.macro.aggregator.domain.usecase.GetNewsArticlesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val getNewsArticlesUseCase: GetNewsArticlesUseCase,
    private val summaryRepository: SummaryRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _sentimentFilter = MutableStateFlow("ALL")
    val sentimentFilter = _sentimentFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _scrapeStatusMessage = MutableStateFlow<String?>(null)
    val scrapeStatusMessage = _scrapeStatusMessage.asStateFlow()

    private val _showBookmarkedOnly = MutableStateFlow(false)
    val showBookmarkedOnly = _showBookmarkedOnly.asStateFlow()

    // 1. Get News articles combining bookmarks toggle, search and sentiment filters
    val newsArticles: StateFlow<List<NewsArticle>> = combine(
        getNewsArticlesUseCase(null), // fetch all
        _sentimentFilter,
        _searchQuery,
        _showBookmarkedOnly
    ) { articles, sentiment, query, bookmarkedOnly ->
        articles.filter { article ->
            val matchesSentiment = sentiment == "ALL" || article.sentiment.uppercase() == sentiment.uppercase()
            val matchesQuery = query.isBlank() ||
                    article.title.contains(query, ignoreCase = true) ||
                    (article.summary?.contains(query, ignoreCase = true) == true) ||
                    article.keywords.any { it.contains(query, ignoreCase = true) }
            val matchesBookmark = !bookmarkedOnly || article.isBookmarked

            matchesSentiment && matchesQuery && matchesBookmark
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. Fetch daily AI Macro Brief
    private val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    val dailySummary: StateFlow<DailySummary?> = summaryRepository.getDailySummary(todayStr)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        refreshNews()
    }

    fun refreshNews() {
        viewModelScope.launch {
            _isRefreshing.value = true
            getNewsArticlesUseCase.refresh()
            summaryRepository.refreshSummary(todayStr)
            _isRefreshing.value = false
        }
    }

    fun setSentimentFilter(sentiment: String) {
        _sentimentFilter.value = sentiment
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmarkedOnly() {
        _showBookmarkedOnly.value = !_showBookmarkedOnly.value
    }

    fun toggleBookmark(article: NewsArticle) {
        viewModelScope.launch {
            getNewsArticlesUseCase.toggleBookmark(article.id, !article.isBookmarked)
        }
    }

    fun triggerScrape() {
        viewModelScope.launch {
            _scrapeStatusMessage.value = "Requesting server to scrap news..."
            val result = getNewsArticlesUseCase.triggerScrape()
            result.onSuccess {
                _scrapeStatusMessage.value = "News scrape complete! Fetching caches..."
                getNewsArticlesUseCase.refresh()
            }.onFailure {
                _scrapeStatusMessage.value = "Scrapers failed (server down/offline): ${it.localizedMessage}"
            }
            delay(3000)
            _scrapeStatusMessage.value = null
        }
    }
}
