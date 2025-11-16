package com.example.network.api

import com.example.network.dto.GoogleUserInfoDto
import com.example.network.dto.GoogleCalendarEventsResponseDto
import retrofit2.Response
import retrofit2.http.*

/**
 * 구글 캘린더 API 서비스
 */
interface GoogleCalendarApiService {

    /**
     * 현재 구글 사용자 정보 조회
     */
    @GET("/me")
    suspend fun getCurrentUser(): Response<GoogleUserInfoDto>

    /**
     * 구글 캘린더 이벤트 목록 조회
     *
     * @param timeMin 시작 시간 (RFC3339 형식)
     * @param timeMax 종료 시간 (RFC3339 형식)
     * @param maxResults 최대 결과 개수
     * @param orderBy 정렬 기준 (기본: startTime)
     */
    @GET("/calendar/events")
    suspend fun getCalendarEvents(
        @Query("timeMin") timeMin: String,
        @Query("timeMax") timeMax: String,
        @Query("maxResults") maxResults: Int = 50,
        @Query("orderBy") orderBy: String = "startTime"
    ): Response<GoogleCalendarEventsResponseDto>
}