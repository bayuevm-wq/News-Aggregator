package com.macro.aggregator.data.network

import com.macro.aggregator.data.network.model.*
import retrofit2.http.*

interface ApiService {
    @GET("events")
    suspend fun getEvents(
        @Query("country") country: String? = null,
        @Query("impact_level") impactLevel: String? = null
    ): List<NetworkEconomicEvent>

    @POST("events/trigger-scrape")
    suspend fun triggerEventScrape(
        @Header("X-API-Key") apiKey: String = "admin-secret-api-key-for-triggering-jobs"
    ): TriggerResponse

    @GET("news")
    suspend fun getNews(
        @Query("sentiment") sentiment: String? = null
    ): List<NetworkNewsArticle>

    @POST("news/trigger-scrape")
    suspend fun triggerNewsScrape(
        @Header("X-API-Key") apiKey: String = "admin-secret-api-key-for-triggering-jobs"
    ): TriggerResponse

    @GET("summaries/daily")
    suspend fun getDailySummary(
        @Query("summary_date") date: String? = null
    ): NetworkDailySummary

    @POST("subscriptions")
    suspend fun createSubscription(
        @Body request: SubscriptionRequest
    ): Any

    @DELETE("subscriptions")
    suspend fun unsubscribe(
        @Query("email") email: String
    ): Any
}
