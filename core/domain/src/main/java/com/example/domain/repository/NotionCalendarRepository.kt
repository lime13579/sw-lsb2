package com.example.domain.repository

import com.example.domain.model.calendar.CalendarEvent
import kotlinx.coroutines.flow.Flow

interface NotionCalendarRepository {
    fun getNotionCalendarEvents(): Flow<List<CalendarEvent>>
}
