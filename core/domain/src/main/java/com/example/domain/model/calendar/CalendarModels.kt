// CalendarModels.kt
package com.example.domain.model.calendar

data class CalendarEvent(
    val id: String,
    val summary: String,
    val startDate: String,
    val endDate: String,
    val description: String?,
    val location: String?
)
