package com.example.network.api

import com.example.network.dto.UserMeResponseDto
import com.example.network.dto.LogoutResponseDto
import retrofit2.Response
import retrofit2.http.*

/**
 * 인증 관련 API 서비스
 */
interface AuthApiService {

    /**
     * 현재 로그인한 사용자 정보 조회
     * Authorization: Bearer <accessToken> 필요
     */
    @GET("/me")
    suspend fun getCurrentUser(): Response<UserMeResponseDto>

    /**
     * 구글 연동 해제 (로그아웃)
     * Authorization: Bearer <accessToken> 필요
     *
     * @param userId 사용자 ID
     */
    @POST("/logout/{id}")
    suspend fun logout(
        @Path("id") userId: Long
    ): Response<LogoutResponseDto>
}