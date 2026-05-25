package com.macro.aggregator.di

import android.content.Context
import androidx.room.Room
import com.macro.aggregator.data.local.AppDatabase
import com.macro.aggregator.data.local.dao.EventDao
import com.macro.aggregator.data.local.dao.NewsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "macro_aggregator_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideEventDao(db: AppDatabase): EventDao = db.eventDao()

    @Provides
    fun provideNewsDao(db: AppDatabase): NewsDao = db.newsDao()
}
