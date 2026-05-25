package com.macro.aggregator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "economic_events")
data class RoomEconomicEvent(
    @PrimaryKey val id: String,
    val title: String,
    val currency: String,
    val eventTime: String,
    val forecast: String?,
    val previous: String?,
    val actual: String?,
    val impactLevel: String,
    val category: String?,
    val centralBank: String?,
    val sector: String?,
    val assetClass: String?,
    val sourceUrl: String?,
    
    // Flat mapping Country relationship properties into the SQLite columns
    val countryId: String,
    val countryName: String,
    val countryCode: String,
    val countryCurrency: String,
    
    val createdAt: String
)
