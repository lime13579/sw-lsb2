// NetworkModule.kt 수정 가이드

// ===== 기존 NetworkModule에 추가할 내용 =====

package com.example.data.di

import com.example.network.interceptor.AuthInterceptor  // ⭐ 추가
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // ===== OkHttpClient에 AuthInterceptor 추가 =====
    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor  // ⭐ Interceptor 주입
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)  // ⭐ 토큰 자동 주입
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // ===== AWS 서버용 Retrofit (기존 유지) =====
    @Provides
    @Singleton
    @Named("aws")
    fun provideAwsRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // ===== 한국 서버용 Retrofit (기존 유지) =====
    @Provides
    @Singleton
    @Named("korean")
    fun provideKoreanRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://coverdreamit.iptime.org:8080/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}

// ===== 핵심 변경사항 요약 =====
/*
1. AuthInterceptor를 파라미터로 추가
2. OkHttpClient.Builder()에 .addInterceptor(authInterceptor) 추가
3. 이제 모든 API 요청에 자동으로 "Authorization: Bearer JWT" 헤더가 추가됨!
*/