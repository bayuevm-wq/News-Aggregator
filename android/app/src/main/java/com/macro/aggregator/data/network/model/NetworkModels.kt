package com.macro.aggregator.data.network.model

import com.google.gson.annotations.SerializedName

data class NetworkCountry(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: String,
    @SerializedName("currency") val currency: String
)

data class NetworkEconomicEvent(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("event_time") val eventTime: String,
    @SerializedName("forecast") val forecast: String?,
    @SerializedName("previous") val previous: String?,
    @SerializedName("actual") val actual: String?,
    @SerializedName("impact_level") val impactLevel: String,
    @SerializedName("category") val category: String?,
    @SerializedName("central_bank") val centralBank: String?,
    @SerializedName("sector") val sector: String?,
    @SerializedName("asset_class") val assetClass: String?,
    @SerializedName("source_url") val sourceUrl: String?,
    @SerializedName("country") val country: NetworkCountry,
    @SerializedName("created_at") val createdAt: String
)

data class NetworkKeyword(
    @SerializedName("id") val id: String,
    @SerializedName("word") val word: String,
    @SerializedName("category") val category: String,
    @SerializedName("is_active") val isActive: Boolean
)

data class NetworkNewsArticle(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("source") val source: String,
    @SerializedName("url") val url: String,
    @SerializedName("published_at") val publishedAt: String,
    @SerializedName("sentiment") val sentiment: String?,
    @SerializedName("sentiment_score") val sentimentScore: Double?,
    @SerializedName("summary") val summary: String?,
    @SerializedName("keywords") val keywords: List<NetworkKeyword>?,
    @SerializedName("created_at") val createdAt: String
)

data class NetworkDailySummary(
    @SerializedName("id") val id: String,
    @SerializedName("summary_date") val summaryDate: String,
    @SerializedName("short_summary") val shortSummary: String,
    @SerializedName("detailed_summary") val detailedSummary: String,
    @SerializedName("market_impact") val marketImpact: String,
    @SerializedName("structured_json") val structuredJson: NetworkStructuredJson?
)

data class NetworkStructuredJson(
    @SerializedName("key_takeaways") val keyTakeaways: List<String>?,
    @SerializedName("market_sentiment") val marketSentiment: String?
)

data class TriggerResponse(
    @SerializedName("message") val message: String,
    @SerializedName("task_id") val taskId: String
)

data class SubscriptionRequest(
    @SerializedName("email") val email: String,
    @SerializedName("preferences") val preferences: NetworkPreferences
)

data class NetworkPreferences(
    @SerializedName("min_impact") val minImpact: String,
    @SerializedName("countries") val countries: List<String>,
    @SerializedName("currencies") val currencies: List<String>
)
