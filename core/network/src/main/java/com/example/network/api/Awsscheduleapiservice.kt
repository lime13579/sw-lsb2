package com.example.network.api

import com.example.network.dto.AwsScheduleResponseDto
import com.example.network.dto.AwsScheduleCreateRequestDto
import retrofit2.http.*

/**
 * AWS OwnSchedule API Service
 * Base URL: http://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/
 */
interface AwsScheduleApiService {

    /**
     * 전체 일정 목록 조회
     * GET /api/schedules
     */
    @GET("api/schedules")  // ✅ /api/ prefix 추가!
    suspend fun getAllSchedules(): List<AwsScheduleResponseDto>

    /**
     * 특정 일정 조회
     * GET /api/schedules/{id}
     */
    @GET("api/schedules/{id}")  // ✅ /api/ prefix 추가!
    suspend fun getSchedule(@Path("id") id: Long): AwsScheduleResponseDto

    /**
     * 일정 생성
     * POST /api/schedules
     */
    @POST("api/schedules")  // ✅ /api/ prefix 추가!
    suspend fun createSchedule(@Body request: AwsScheduleCreateRequestDto): AwsScheduleResponseDto

    /**
     * 일정 수정
     * PUT /api/schedules/{id}
     */
    @PUT("api/schedules/{id}")  // ✅ /api/ prefix 추가!
    suspend fun updateSchedule(
        @Path("id") id: Long,
        @Body request: AwsScheduleCreateRequestDto
    ): AwsScheduleResponseDto

    /**
     * 일정 삭제
     * DELETE /api/schedules/{id}
     */
    @DELETE("api/schedules/{id}")  // ✅ /api/ prefix 추가!
    suspend fun deleteSchedule(@Path("id") id: Long)
}