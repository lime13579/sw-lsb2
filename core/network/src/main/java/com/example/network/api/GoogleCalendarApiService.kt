// GoogleCalendarApiService.kt
package com.example.network.api

import com.example.network.dto.CalendarEventsResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface GoogleCalendarApiService {
    @GET("calendar/v3/calendars/primary/events")
    suspend fun getCalendarEvents(
        @Header("Authorization") accessToken: String,
        @Query("timeMin") timeMin: String,
        @Query("maxResults") maxResults: Int = 10,
        @Query("orderBy") orderBy: String = "startTime",
        @Query("singleEvents") singleEvents: Boolean = true
    ): CalendarEventsResponse
}
