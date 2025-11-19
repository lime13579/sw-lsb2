package com.example.domain.model.calendar

enum class CalendarSource { GOOGLE, NOTION }

data class CalendarEvent(
    val id: String,
    val title: String,
    val startDate: String,
    val endDate: String,
    val description: String?,
    val location: String?,
    val source: CalendarSource
)
