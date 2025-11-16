package com.example.network.dto

import com.google.gson.annotations.SerializedName

/**
 * 구글 사용자 정보 응답 DTO
 */
data class GoogleUserInfoDto(
    @SerializedName("authenticated")
    val authenticated: Boolean,

    @SerializedName("subject")
    val subject: String?,

    @SerializedName("email")
    val email: String?,

    @SerializedName("name")
    val name: String?
)

/**
 * 구글 캘린더 이벤트 목록 응답 DTO
 */
data class GoogleCalendarEventsResponseDto(
    @SerializedName("kind")
    val kind: String,

    @SerializedName("etag")
    val etag: String,

    @SerializedName("summary")
    val summary: String?,

    @SerializedName("items")
    val items: List<GoogleCalendarEventDto>
)

/**
 * 구글 캘린더 개별 이벤트 DTO
 */
data class GoogleCalendarEventDto(
    @SerializedName("id")
    val id: String,

    @SerializedName("summary")
    val summary: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("location")
    val location: String?,

    @SerializedName("start")
    val start: EventDateTimeDto,

    @SerializedName("end")
    val end: EventDateTimeDto,

    @SerializedName("status")
    val status: String?,

    @SerializedName("htmlLink")
    val htmlLink: String?
)

/**
 * 이벤트 시간 정보 DTO
 */
data class EventDateTimeDto(
    @SerializedName("dateTime")
    val dateTime: String?,

    @SerializedName("date")
    val date: String?,

    @SerializedName("timeZone")
    val timeZone: String?
)