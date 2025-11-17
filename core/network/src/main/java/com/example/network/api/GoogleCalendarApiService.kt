package com.example.network.api


interface GoogleCalendarApiService {
    suspend fun getCalendarEvents(
        @Query("timeMin") timeMin: String,
}