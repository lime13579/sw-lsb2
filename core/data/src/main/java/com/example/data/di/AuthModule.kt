package com.example.data.di

import com.example.data.manager.TokenManagerImpl
import com.example.data.repository.AuthRepositoryImpl
import com.example.domain.manager.TokenManager
import com.example.domain.repository.AuthRepository
import com.example.network.api.AuthApiService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

/**
 * 인증 관련 DI 모듈
 */
@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    /**
     * AuthApiService 제공
     * AWS 서버용 Retrofit 인스턴스 사용
     */
    @Provides
    @Singleton
    fun provideAuthApiService(
        @Named("aws") retrofit: Retrofit
    ): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }
}

/**
 * 인증 관련 Binding 모듈
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthBindModule {

    @Binds
    @Singleton
    abstract fun bindTokenManager(
        impl: TokenManagerImpl
    ): TokenManager

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}