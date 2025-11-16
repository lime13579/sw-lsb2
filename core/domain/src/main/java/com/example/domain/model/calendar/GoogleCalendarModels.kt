package com.example.domain.model.calendar

import java.util.Calendar

/**
 * 구글 사용자 정보
 */
data class GoogleUserInfo(
    val isAuthenticated: Boolean,
    val email: String?,
    val name: String?
)

/**
 * 구글 캘린더 이벤트
 */
data class GoogleCalendarEvent(
    val id: String,
    val title: String,
    val description: String?,
    val location: String?,
    val startDateTime: Calendar,
    val endDateTime: Calendar,
    val isAllDay: Boolean,
    val htmlLink: String?
)

/**
 * 캘린더 이벤트 필터 (API 24+ 호환)
 */
data class CalendarEventFilter(
    val startDate: Calendar,
    val endDate: Calendar,
    val maxResults: Int = 50
)