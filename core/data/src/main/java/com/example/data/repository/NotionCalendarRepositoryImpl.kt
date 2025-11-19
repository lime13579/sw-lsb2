package com.example.data.repository

import com.example.domain.model.calendar.CalendarEvent
import com.example.domain.repository.NotionCalendarRepository
import com.example.network.api.NotionApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import android.util.Log
import com.example.domain.model.calendar.CalendarSource

class NotionCalendarRepositoryImpl @Inject constructor(
    private val notionApiService: NotionApiService
) : NotionCalendarRepository {

    private val NOTION_TOKEN = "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"
    private val DATABASE_ID = "2ae4990e-407d-8122-8149-d015bfcad06a"

    private val TITLE_FIELD = "Name"
    private val DATE_FIELD = "Due date"

    override fun getNotionCalendarEvents(): Flow<List<CalendarEvent>> = flow {
        try {
            Log.d("NotionCalendar", "🔄 노션 캘린더 로드 시작...")

            val authHeader = "Bearer $NOTION_TOKEN"

            // 🆕 Core API 버전 사용 (2022-06-28)
            val response = notionApiService.queryDatabase(
                databaseId = DATABASE_ID,
                token = authHeader,
                version = "2022-06-28"
            )

            Log.d("NotionCalendar", "✅ 응답 성공! ${response.results.size}개")

            val events = response.results.mapNotNull { page ->
                val properties = page.properties

                val title = properties[TITLE_FIELD]?.title?.firstOrNull()?.plainText
                    ?: return@mapNotNull null

                val dateProperty = properties[DATE_FIELD]?.date
                    ?: return@mapNotNull null

                CalendarEvent(
                    id = page.id,
                    title = title,
                    startDate = dateProperty.start,
                    endDate = dateProperty.end ?: dateProperty.start,
                    description = null,
                    location = null,
                    source = CalendarSource.NOTION                   // 🟣 노션 소스
                )
            }

            Log.d("NotionCalendar", "✅ 일정 ${events.size}개 로드 완료")
            emit(events)

        } catch (e: Exception) {
            Log.e("NotionCalendar", "❌ 오류: ${e.message}")
            e.printStackTrace()
            emit(emptyList())
        }
    }
}
