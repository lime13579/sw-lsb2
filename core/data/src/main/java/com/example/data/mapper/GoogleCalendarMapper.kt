package com.example.data.mapper

import com.example.domain.model.calendar.GoogleCalendarEvent
import com.example.domain.model.calendar.GoogleUserInfo
import com.example.network.dto.GoogleCalendarEventDto
import com.example.network.dto.GoogleUserInfoDto
import java.text.SimpleDateFormat
import java.util.*

/**
 * 구글 캘린더 DTO <-> Domain 변환 Mapper
 */
object GoogleCalendarMapper {

    private val ISO_FORMAT = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    /**
     * GoogleUserInfoDto -> GoogleUserInfo
     */
    fun toDomain(dto: GoogleUserInfoDto): GoogleUserInfo {
        return GoogleUserInfo(
            isAuthenticated = dto.authenticated,
            email = dto.email,
            name = dto.name
        )
    }

    /**
     * GoogleCalendarEventDto -> GoogleCalendarEvent
     */
    fun toDomain(dto: GoogleCalendarEventDto): GoogleCalendarEvent {
        return GoogleCalendarEvent(
            id = dto.id,
            title = dto.summary ?: "제목 없음",
            description = dto.description,
            location = dto.location,
            startDateTime = parseDateTime(dto.start.dateTime ?: dto.start.date),
            endDateTime = parseDateTime(dto.end.dateTime ?: dto.end.date),
            isAllDay = dto.start.dateTime == null,
            htmlLink = dto.htmlLink
        )
    }

    /**
     * RFC3339 문자열을 Calendar로 변환
     */
    private fun parseDateTime(dateTimeString: String?): Calendar {
        if (dateTimeString == null) {
            return Calendar.getInstance()
        }

        return try {
            val date = ISO_FORMAT.parse(dateTimeString)
            Calendar.getInstance().apply {
                time = date ?: Date()
            }
        } catch (e: Exception) {
            // Fallback: 간단한 파싱 시도
            try {
                val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val date = simpleDateFormat.parse(dateTimeString)
                Calendar.getInstance().apply {
                    time = date ?: Date()
                }
            } catch (e2: Exception) {
                Calendar.getInstance()
            }
        }
    }
}