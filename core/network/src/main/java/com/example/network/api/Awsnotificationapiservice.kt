package com.example.network.api

import com.example.network.dto.AwsNotificationResponseDto
import com.example.network.dto.AwsNotificationCreateRequestDto
import retrofit2.http.*

/**
 * AWS Notification API Service
 * Base URL: http://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/
 */
interface AwsNotificationApiService {

    /**
     * 전체 알림 목록 조회
     * GET /api/notifications
     */
    @GET("api/notifications")  // ✅ /api/ prefix 추가!
    suspend fun getAllNotifications(): List<AwsNotificationResponseDto>

    /**
     * 특정 알림 조회
     * GET /api/notifications/{id}
     */
    @GET("api/notifications/{id}")  // ✅ /api/ prefix 추가!
    suspend fun getNotification(@Path("id") id: Long): AwsNotificationResponseDto

    /**
     * 알림 생성
     * POST /api/notifications
     */
    @POST("api/notifications")  // ✅ /api/ prefix 추가!
    suspend fun createNotification(@Body request: AwsNotificationCreateRequestDto): AwsNotificationResponseDto

    /**
     * 알림 삭제
     * DELETE /api/notifications/{id}
     */
    @DELETE("api/notifications/{id}")  // ✅ /api/ prefix 추가!
    suspend fun deleteNotification(@Path("id") id: Long)
}