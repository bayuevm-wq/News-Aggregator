package com.macro.aggregator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_articles")
data class RoomNewsArticle(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val source: String,
    val url: String,
    val publishedAt: String,
    val sentiment: String?,
    val sentimentScore: Double?,
    val summary: String?,
    val isBookmarked: Boolean,
    val createdAt: String
)
