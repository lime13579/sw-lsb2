package com.example.data.repository

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.provider.CalendarContract
import com.example.domain.model.calendar.CalendarEvent
import com.example.domain.model.calendar.CalendarSource
import com.example.domain.repository.CalendarRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class LocalCalendarRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CalendarRepository {

    override fun getCalendarEvents(): Flow<List<CalendarEvent>> = flow {
        val events = mutableListOf<CalendarEvent>()

        // 현재 시간부터 2주 후까지의 이벤트 가져오기
        val now = Calendar.getInstance().timeInMillis
        val twoWeeksLater = Calendar.getInstance().apply {
            add(Calendar.WEEK_OF_YEAR, 2)
        }.timeInMillis

        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND,
            CalendarContract.Events.DESCRIPTION,
            CalendarContract.Events.EVENT_LOCATION
        )

        val selection = "(${CalendarContract.Events.DTSTART} >= ?) AND " +
                "(${CalendarContract.Events.DTSTART} <= ?)"
        val selectionArgs = arrayOf(now.toString(), twoWeeksLater.toString())

        val sortOrder = "${CalendarContract.Events.DTSTART} ASC"

        try {
            val cursor: Cursor? = context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )

            cursor?.use {
                val idColumn = it.getColumnIndex(CalendarContract.Events._ID)
                val titleColumn = it.getColumnIndex(CalendarContract.Events.TITLE)
                val startColumn = it.getColumnIndex(CalendarContract.Events.DTSTART)
                val endColumn = it.getColumnIndex(CalendarContract.Events.DTEND)
                val descColumn = it.getColumnIndex(CalendarContract.Events.DESCRIPTION)
                val locationColumn = it.getColumnIndex(CalendarContract.Events.EVENT_LOCATION)

                val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

                while (it.moveToNext()) {
                    val id = if (idColumn != -1) it.getString(idColumn) else ""
                    val title = if (titleColumn != -1) it.getString(titleColumn) ?: "" else ""
                    val startMillis = if (startColumn != -1) it.getLong(startColumn) else 0L
                    val endMillis = if (endColumn != -1) it.getLong(endColumn) else 0L
                    val description = if (descColumn != -1) it.getString(descColumn) else null
                    val location = if (locationColumn != -1) it.getString(locationColumn) else null

                    events.add(
                        CalendarEvent(
                            id = id,
                            title = title,
                            startDate = dateFormat.format(Date(startMillis)),
                            endDate = dateFormat.format(Date(endMillis)),
                            description = description,
                            location = location,
                            source = CalendarSource.GOOGLE                // 🟢 로컬/구글 소스
                        )
                    )
                }
            }
        } catch (e: SecurityException) {
            // 권한이 없는 경우
            emit(emptyList())
            return@flow
        }

        emit(events)
    }

    override fun saveAccessToken(token: String) {
        // Local Calendar에서는 불필요
    }

    override fun getAccessToken(): String? {
        // Local Calendar에서는 불필요
        return null
    }
}
