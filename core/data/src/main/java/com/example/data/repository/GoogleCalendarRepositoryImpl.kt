package com.example.data.repository

import com.example.data.mapper.GoogleCalendarMapper
import com.example.domain.manager.TokenManager
import com.example.domain.model.calendar.CalendarEventFilter
import com.example.domain.model.calendar.GoogleCalendarEvent
import com.example.domain.model.calendar.GoogleUserInfo
import com.example.domain.repository.GoogleCalendarRepository
import com.example.network.api.GoogleCalendarApiService
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

/**
 * 구글 캘린더 Repository 구현 (토큰 방식, API 24+ 호환)
 */
class GoogleCalendarRepositoryImpl @Inject constructor(
    private val apiService: GoogleCalendarApiService,
    private val tokenManager: TokenManager
) : GoogleCalendarRepository {

    companion object {
        // ISO 8601 포맷 (RFC3339 호환)
        private val ISO_FORMAT = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    override suspend fun getCurrentUser(): Result<GoogleUserInfo> {
        return try {
            val token = tokenManager.getAccessToken()
            if (token == null) {
                return Result.failure(Exception("Not logged in"))
            }

            val response = apiService.getCurrentUser()

            if (response.isSuccessful && response.body() != null) {
                val userInfo = GoogleCalendarMapper.toDomain(response.body()!!)
                Result.success(userInfo)
            } else {
                Result.failure(Exception("구글 사용자 정보를 가져오는데 실패했습니다: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("구글 사용자 정보 조회 중 오류 발생: ${e.message}", e))
        }
    }

    override suspend fun getCalendarEvents(filter: CalendarEventFilter): Result<List<GoogleCalendarEvent>> {
        return try {
            val token = tokenManager.getAccessToken()
            if (token == null) {
                return Result.failure(Exception("Not logged in"))
            }

            // Calendar를 사용하여 RFC3339 형식으로 변환
            val timeMin = formatToRFC3339(filter.startDate)
            val timeMax = formatToRFC3339(filter.endDate)

            val response = apiService.getCalendarEvents(
                timeMin = timeMin,
                timeMax = timeMax,
                maxResults = filter.maxResults
            )

            if (response.isSuccessful && response.body() != null) {
                val events = response.body()!!.items.map { GoogleCalendarMapper.toDomain(it) }
                Result.success(events)
            } else {
                Result.failure(Exception("캘린더 이벤트를 가져오는데 실패했습니다: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("캘린더 이벤트 조회 중 오류 발생: ${e.message}", e))
        }
    }

    override suspend fun getUpcomingEvents(): Result<List<GoogleCalendarEvent>> {
        val now = Calendar.getInstance()
        val weekLater = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 7)
        }

        val filter = CalendarEventFilter(
            startDate = now,
            endDate = weekLater,
            maxResults = 50
        )

        return getCalendarEvents(filter)
    }

    override suspend fun getTodayEvents(): Result<List<GoogleCalendarEvent>> {
        // ⭐ 수정: now 변수 제거 (사용하지 않으므로)
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val filter = CalendarEventFilter(
            startDate = startOfDay,
            endDate = endOfDay,
            maxResults = 50
        )

        return getCalendarEvents(filter)
    }

    /**
     * Calendar를 RFC3339 형식 문자열로 변환 (API 24+ 호환)
     */
    private fun formatToRFC3339(calendar: Calendar): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
        return dateFormat.format(calendar.time)
    }
}