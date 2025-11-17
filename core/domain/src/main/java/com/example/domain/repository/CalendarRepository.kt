// CalendarRepository.kt
package com.example.domain.repository

import com.example.domain.model.calendar.CalendarEvent
import kotlinx.coroutines.flow.Flow

interface CalendarRepository {
    fun getCalendarEvents(): Flow<List<CalendarEvent>>
    fun saveAccessToken(token: String)
    fun getAccessToken(): String?
}
