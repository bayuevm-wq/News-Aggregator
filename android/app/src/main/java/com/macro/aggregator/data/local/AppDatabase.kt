package com.macro.aggregator.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.macro.aggregator.data.local.dao.EventDao
import com.macro.aggregator.data.local.dao.NewsDao
import com.macro.aggregator.data.local.entity.RoomEconomicEvent
import com.macro.aggregator.data.local.entity.RoomNewsArticle

@Database(entities = [RoomEconomicEvent::class, RoomNewsArticle::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun newsDao(): NewsDao
}
