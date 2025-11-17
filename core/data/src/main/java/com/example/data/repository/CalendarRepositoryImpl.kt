// CalendarRepositoryImpl.kt
package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.model.calendar.CalendarEvent
import com.example.domain.repository.CalendarRepository
import com.example.network.api.GoogleCalendarApiService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.Instant
import javax.inject.Inject

class CalendarRepositoryImpl @Inject constructor(
    private val calendarApiService: GoogleCalendarApiService,
    @ApplicationContext private val context: Context
) : CalendarRepository {

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("calendar_prefs", Context.MODE_PRIVATE)
    }

    override fun getCalendarEvents(): Flow<List<CalendarEvent>> = flow {
        val accessToken = getAccessToken()

        if (accessToken.isNullOrEmpty()) {
            emit(emptyList())
            return@flow
        }

        try {
            val response = calendarApiService.getCalendarEvents(
                accessToken = "Bearer $accessToken",
                timeMin = Instant.now().toString(),
                maxResults = 10
            )

            val events = response.items.map { dto ->
                CalendarEvent(
                    id = dto.id,
                    summary = dto.summary,
                    startDate = formatDate(dto.start.dateTime ?: dto.start.date ?: ""),
                    endDate = formatDate(dto.end.dateTime ?: dto.end.date ?: ""),
                    description = dto.description,
                    location = dto.location
                )
            }

            emit(events)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override fun saveAccessToken(token: String) {
        prefs.edit().putString("google_calendar_token", token).apply()
    }

    override fun getAccessToken(): String? {
        return prefs.getString("google_calendar_token", null)
    }

    private fun formatDate(isoDate: String): String {
        // 날짜 포맷 변환 로직
        return isoDate.take(10) // 간단히 YYYY-MM-DD 형식으로
    }
}
