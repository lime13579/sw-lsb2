package com.example.data.di

import com.example.data.repository.GoogleCalendarRepositoryImpl
import com.example.domain.manager.TokenManager
import com.example.domain.repository.GoogleCalendarRepository
import com.example.domain.usecase.calendar.*
import com.example.network.api.GoogleCalendarApiService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

/**
 * 구글 캘린더 관련 의존성 주입 모듈
 */
@Module
@InstallIn(SingletonComponent::class)
object GoogleCalendarModule {

    /**
     * GoogleCalendarApiService 제공
     * AWS 서버용 Retrofit 인스턴스 사용
     */
    @Provides
    @Singleton
    fun provideGoogleCalendarApiService(
        @Named("aws") retrofit: Retrofit
    ): GoogleCalendarApiService {
        return retrofit.create(GoogleCalendarApiService::class.java)
    }

    /**
     * ⭐ 수정: TokenManager도 주입받아서 전달
     */
    @Provides
    @Singleton
    fun provideGoogleCalendarRepository(
        apiService: GoogleCalendarApiService,
        tokenManager: TokenManager  // ⭐ 추가!
    ): GoogleCalendarRepository {
        return GoogleCalendarRepositoryImpl(apiService, tokenManager)  // ⭐ 두 파라미터 전달
    }

    /**
     * GetGoogleUserInfoUseCase 제공
     */
    @Provides
    @Singleton
    fun provideGetGoogleUserInfoUseCase(
        repository: GoogleCalendarRepository
    ): GetGoogleUserInfoUseCase {
        return GetGoogleUserInfoUseCase(repository)
    }

    /**
     * GetGoogleCalendarEventsUseCase 제공
     */
    @Provides
    @Singleton
    fun provideGetGoogleCalendarEventsUseCase(
        repository: GoogleCalendarRepository
    ): GetGoogleCalendarEventsUseCase {
        return GetGoogleCalendarEventsUseCase(repository)
    }

    /**
     * GetUpcomingGoogleEventsUseCase 제공
     */
    @Provides
    @Singleton
    fun provideGetUpcomingGoogleEventsUseCase(
        repository: GoogleCalendarRepository
    ): GetUpcomingGoogleEventsUseCase {
        return GetUpcomingGoogleEventsUseCase(repository)
    }

    /**
     * GetTodayGoogleEventsUseCase 제공
     */
    @Provides
    @Singleton
    fun provideGetTodayGoogleEventsUseCase(
        repository: GoogleCalendarRepository
    ): GetTodayGoogleEventsUseCase {
        return GetTodayGoogleEventsUseCase(repository)
    }

    /**
     * GoogleCalendarUseCases 제공 (통합)
     */
    @Provides
    @Singleton
    fun provideGoogleCalendarUseCases(
        getGoogleUserInfo: GetGoogleUserInfoUseCase,
        getGoogleCalendarEvents: GetGoogleCalendarEventsUseCase,
        getUpcomingGoogleEvents: GetUpcomingGoogleEventsUseCase,
        getTodayGoogleEvents: GetTodayGoogleEventsUseCase
    ): GoogleCalendarUseCases {
        return GoogleCalendarUseCases(
            getGoogleUserInfo = getGoogleUserInfo,
            getGoogleCalendarEvents = getGoogleCalendarEvents,
            getUpcomingGoogleEvents = getUpcomingGoogleEvents,
            getTodayGoogleEvents = getTodayGoogleEvents
        )
    }
}