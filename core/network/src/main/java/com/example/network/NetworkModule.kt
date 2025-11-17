package com.example.network

import com.example.domain.repository.AuthRepository
import com.example.domain.manager.TokenManager
import com.example.network.api.AuthApiService
import com.example.network.api.AwsIssueApiService
import com.example.network.api.AwsNotificationApiService
import com.example.network.api.AwsScheduleApiService
import com.example.network.api.AwsUserApiService
import com.example.network.api.DashboardApiService
import com.example.network.api.ProjectApiService
import com.example.network.api.IssueApiService
import com.example.network.api.MeApiService
import com.example.network.api.CodeApiService
import com.example.network.api.NotionApiService
import com.example.network.interceptor.AuthInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "http://coverdreamit.iptime.org:8401/portal/"
    private const val DASHBOARD_BASE_URL = "http://coverdreamit.iptime.org:8402/"
    private const val CODE_BASE_URL = "http://coverdreamit.iptime.org:8401/portal/"

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().also { interceptor ->
            interceptor.level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(
        tokenManager: TokenManager
    ): AuthInterceptor {
        return AuthInterceptor(tokenManager)
    }

    // 🆕 GsonConverterFactory Provider 추가
    @Provides
    @Singleton
    fun provideGsonConverterFactory(): GsonConverterFactory {
        return GsonConverterFactory.create()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // 기존 8401/portal/용 Retrofit (Auth, Project, Profile 등)
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory  // 🆕 매개변수 추가
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(gsonConverterFactory)  // 🆕 주입받은 것 사용
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProjectApiService(retrofit: Retrofit): ProjectApiService {
        return retrofit.create(ProjectApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideMeApiService(retrofit: Retrofit): MeApiService {
        return retrofit.create(MeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCodeApiService(retrofit: Retrofit): CodeApiService {
        return retrofit.create(CodeApiService::class.java)
    }

    // Dashboard 전용 Retrofit (8402 포트)
    @Provides
    @Singleton
    @Named("dashboard")
    fun provideDashboardRetrofit(
        okHttpClient: OkHttpClient,
        gsonConverterFactory: GsonConverterFactory  // 🆕 매개변수 추가
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(DASHBOARD_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(gsonConverterFactory)  // 🆕 주입받은 것 사용
            .build()
    }

    @Provides
    @Singleton
    fun provideDashboardApiService(
        @Named("dashboard") dashboardRetrofit: Retrofit
    ): DashboardApiService {
        return dashboardRetrofit.create(DashboardApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideIssueApiService(
        @Named("dashboard") dashboardRetrofit: Retrofit
    ): IssueApiService {
        return dashboardRetrofit.create(IssueApiService::class.java)
    }

    // ========================================
    // AWS 서버 (새로 추가)
    // ========================================
    @Provides
    @Singleton
    @Named("aws")
    fun provideAwsRetrofit(
        gsonConverterFactory: GsonConverterFactory  // 🆕 매개변수 추가
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/")
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(gsonConverterFactory)  // 🆕 주입받은 것 사용
            .build()
    }

    // AWS API Services
    @Provides
    @Singleton
    fun provideAwsIssueApiService(@Named("aws") retrofit: Retrofit): AwsIssueApiService {
        return retrofit.create(AwsIssueApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAwsUserApiService(@Named("aws") retrofit: Retrofit): AwsUserApiService {
        return retrofit.create(AwsUserApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAwsNotificationApiService(@Named("aws") retrofit: Retrofit): AwsNotificationApiService {
        return retrofit.create(AwsNotificationApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAwsScheduleApiService(@Named("aws") retrofit: Retrofit): AwsScheduleApiService {
        return retrofit.create(AwsScheduleApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideNotionApiService(): NotionApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.notion.com/")
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NotionApiService::class.java)
    }
}
