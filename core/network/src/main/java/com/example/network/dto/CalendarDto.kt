// CalendarDto.kt
package com.example.network.dto

import com.google.gson.annotations.SerializedName

data class CalendarEventsResponse(
    @SerializedName("items")
    val items: List<CalendarEventDto>
)

data class CalendarEventDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("summary")
    val summary: String,
    @SerializedName("start")
    val start: EventDateTime,
    @SerializedName("end")
    val end: EventDateTime,
    @SerializedName("description")
    val description: String?,
    @SerializedName("location")
    val location: String?
)

data class EventDateTime(
    @SerializedName("dateTime")
    val dateTime: String?,
    @SerializedName("date")
    val date: String?
)
