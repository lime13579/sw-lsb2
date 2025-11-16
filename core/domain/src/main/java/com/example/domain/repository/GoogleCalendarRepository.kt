package com.example.domain.repository

import com.example.domain.model.calendar.CalendarEventFilter
import com.example.domain.model.calendar.GoogleCalendarEvent
import com.example.domain.model.calendar.GoogleUserInfo
import kotlinx.coroutines.flow.Flow

/**
 * 구글 캘린더 Repository 인터페이스
 */
interface GoogleCalendarRepository {

    /**
     * 현재 인증된 구글 사용자 정보 조회
     *
     * @return 구글 사용자 정보 Flow
     */
    suspend fun getCurrentUser(): Result<GoogleUserInfo>

    /**
     * 구글 캘린더 이벤트 목록 조회
     *
     * @param filter 이벤트 필터 (기간, 최대 결과 수)
     * @return 구글 캘린더 이벤트 목록
     */
    suspend fun getCalendarEvents(
        filter: CalendarEventFilter
    ): Result<List<GoogleCalendarEvent>>

    /**
     * 최근 구글 캘린더 이벤트 조회 (앞으로 7일)
     *
     * @return 최근 이벤트 목록
     */
    suspend fun getUpcomingEvents(): Result<List<GoogleCalendarEvent>>

    /**
     * 오늘의 구글 캘린더 이벤트 조회
     *
     * @return 오늘 이벤트 목록
     */
    suspend fun getTodayEvents(): Result<List<GoogleCalendarEvent>>
}