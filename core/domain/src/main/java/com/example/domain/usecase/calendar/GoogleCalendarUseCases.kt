package com.example.domain.usecase.calendar

import com.example.domain.model.calendar.CalendarEventFilter
import com.example.domain.model.calendar.GoogleCalendarEvent
import com.example.domain.model.calendar.GoogleUserInfo
import com.example.domain.repository.GoogleCalendarRepository
import java.time.ZonedDateTime
import javax.inject.Inject

/**
 * 구글 사용자 인증 상태 확인 UseCase
 */
class GetGoogleUserInfoUseCase @Inject constructor(
    private val repository: GoogleCalendarRepository
) {
    suspend operator fun invoke(): Result<GoogleUserInfo> {
        return repository.getCurrentUser()
    }
}

/**
 * 구글 캘린더 이벤트 목록 조회 UseCase
 */
class GetGoogleCalendarEventsUseCase @Inject constructor(
    private val repository: GoogleCalendarRepository
) {
    suspend operator fun invoke(filter: CalendarEventFilter): Result<List<GoogleCalendarEvent>> {
        return repository.getCalendarEvents(filter)
    }
}

/**
 * 다가오는 구글 캘린더 이벤트 조회 UseCase (앞으로 7일)
 */
class GetUpcomingGoogleEventsUseCase @Inject constructor(
    private val repository: GoogleCalendarRepository
) {
    suspend operator fun invoke(): Result<List<GoogleCalendarEvent>> {
        return repository.getUpcomingEvents()
    }
}

/**
 * 오늘의 구글 캘린더 이벤트 조회 UseCase
 */
class GetTodayGoogleEventsUseCase @Inject constructor(
    private val repository: GoogleCalendarRepository
) {
    suspend operator fun invoke(): Result<List<GoogleCalendarEvent>> {
        return repository.getTodayEvents()
    }
}

/**
 * 구글 캘린더 통합 UseCases 모음
 */
data class GoogleCalendarUseCases(
    val getGoogleUserInfo: GetGoogleUserInfoUseCase,
    val getGoogleCalendarEvents: GetGoogleCalendarEventsUseCase,
    val getUpcomingGoogleEvents: GetUpcomingGoogleEventsUseCase,
    val getTodayGoogleEvents: GetTodayGoogleEventsUseCase
)