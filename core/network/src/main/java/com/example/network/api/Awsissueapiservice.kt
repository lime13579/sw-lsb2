package com.example.network.api

import com.example.network.dto.AwsIssueResponseDto
import com.example.network.dto.AwsIssueCreateRequestDto
import retrofit2.http.*

/**
 * AWS Issue API Service
 * Base URL: http://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/
 */
interface AwsIssueApiService {

    /**
     * 전체 이슈 목록 조회
     * GET /api/issues
     */
    @GET("api/issues")  // ✅ /api/ prefix 추가!
    suspend fun getAllIssues(): List<AwsIssueResponseDto>

    /**
     * 특정 이슈 조회
     * GET /api/issues/{id}
     */
    @GET("api/issues/{id}")  // ✅ /api/ prefix 추가!
    suspend fun getIssue(@Path("id") id: Long): AwsIssueResponseDto

    /**
     * 이슈 생성
     * POST /api/issues
     */
    @POST("api/issues")  // ✅ /api/ prefix 추가!
    suspend fun createIssue(@Body request: AwsIssueCreateRequestDto): AwsIssueResponseDto

    /**
     * 이슈 수정
     * PUT /api/issues/{id}
     */
    @PUT("api/issues/{id}")  // ✅ /api/ prefix 추가!
    suspend fun updateIssue(
        @Path("id") id: Long,
        @Body request: AwsIssueCreateRequestDto
    ): AwsIssueResponseDto

    /**
     * 이슈 삭제
     * DELETE /api/issues/{id}
     */
    @DELETE("api/issues/{id}")  // ✅ /api/ prefix 추가!
    suspend fun deleteIssue(@Path("id") id: Long)
}