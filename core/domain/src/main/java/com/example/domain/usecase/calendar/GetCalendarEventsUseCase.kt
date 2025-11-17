// GetCalendarEventsUseCase.kt
package com.example.domain.usecase.calendar

import com.example.domain.model.calendar.CalendarEvent
import com.example.domain.repository.CalendarRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCalendarEventsUseCase @Inject constructor(
    private val calendarRepository: CalendarRepository
) {
    operator fun invoke(): Flow<List<CalendarEvent>> {
        return calendarRepository.getCalendarEvents()
    }
}
