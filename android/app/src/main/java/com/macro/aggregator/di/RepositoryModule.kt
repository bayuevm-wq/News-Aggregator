package com.macro.aggregator.di

import com.macro.aggregator.data.repository.EventRepositoryImpl
import com.macro.aggregator.data.repository.NewsRepositoryImpl
import com.macro.aggregator.data.repository.SummaryRepositoryImpl
import com.macro.aggregator.domain.repository.EventRepository
import com.macro.aggregator.domain.repository.NewsRepository
import com.macro.aggregator.domain.repository.SummaryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEventRepository(
        eventRepositoryImpl: EventRepositoryImpl
    ): EventRepository

    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        newsRepositoryImpl: NewsRepositoryImpl
    ): NewsRepository

    @Binds
    @Singleton
    abstract fun bindSummaryRepository(
        summaryRepositoryImpl: SummaryRepositoryImpl
    ): SummaryRepository
}
