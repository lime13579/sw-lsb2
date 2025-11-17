package com.example.data.di

import com.example.data.repository.AuthRepositoryImpl
import com.example.domain.repository.AuthRepository
import com.example.data.manager.TokenManagerImpl
import com.example.data.repository.LocalCalendarRepositoryImpl
import com.example.data.repository.MockUnifiedRepositoryImpl
import com.example.data.repository.NotionCalendarRepositoryImpl
import com.example.domain.manager.TokenManager
import com.example.domain.repository.CalendarRepository
import com.example.domain.repository.NotionCalendarRepository
import com.example.domain.repository.UnifiedRepository
import com.example.network.api.MeApiService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
    @Binds
    @Singleton
    abstract fun bindTokenManager(
        tokenManagerImpl: TokenManagerImpl
    ): TokenManager
    // 🆕 Calendar Repository 추가
    // 🔑 로컬 캘린더 (구글, Outlook 등)
    @Binds
    @Singleton
    abstract fun bindCalendarRepository(
        localCalendarRepositoryImpl: LocalCalendarRepositoryImpl
    ): CalendarRepository

    // 🔑 노션 캘린더
    @Binds
    @Singleton
    abstract fun bindNotionCalendarRepository(
        notionCalendarRepositoryImpl: NotionCalendarRepositoryImpl
    ): NotionCalendarRepository
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryProvidesModule {

    @Provides
    @Singleton
    fun provideUnifiedRepository(): UnifiedRepository {
        return MockUnifiedRepositoryImpl()
    }
}
