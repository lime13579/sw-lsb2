package com.example.network.api

import com.example.network.dto.AwsUserResponseDto
import com.example.network.dto.AwsUserCreateRequestDto
import retrofit2.http.*

/**
 * AWS User API Service
 * Base URL: http://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/
 */
interface AwsUserApiService {

    /**
     * 전체 사용자 목록 조회
     * GET /api/users
     */
    @GET("api/users")  // ✅ /api/ prefix 추가!
    suspend fun getAllUsers(): List<AwsUserResponseDto>

    /**
     * 특정 사용자 조회
     * GET /api/users/{id}
     */
    @GET("api/users/{id}")  // ✅ /api/ prefix 추가!
    suspend fun getUser(@Path("id") id: Long): AwsUserResponseDto

    /**
     * 사용자 생성
     * POST /api/users
     */
    @POST("api/users")  // ✅ /api/ prefix 추가!
    suspend fun createUser(@Body request: AwsUserCreateRequestDto): AwsUserResponseDto

    /**
     * 사용자 수정
     * PUT /api/users/{id}
     */
    @PUT("api/users/{id}")  // ✅ /api/ prefix 추가!
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body request: AwsUserCreateRequestDto
    ): AwsUserResponseDto

    /**
     * 사용자 삭제
     * DELETE /api/users/{id}
     */
    @DELETE("api/users/{id}")  // ✅ /api/ prefix 추가!
    suspend fun deleteUser(@Path("id") id: Long)
}