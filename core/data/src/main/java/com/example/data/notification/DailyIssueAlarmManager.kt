package com.example.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.jvm.java

@Singleton
class DailyIssueAlarmManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        // 알람 정보
        private const val TAG = "DailyIssueAlarm"
        private const val PREFS_NAME = "issue_alarm_prefs"
        private const val KEY_ISSUE_ID = "issue_id_"
        private const val KEY_ISSUE_TITLE = "issue_title_"
        private const val KEY_END_DATE = "end_date_"
        private const val KEY_NOTIFICATION_HOUR = "notification_hour_"  // 🆕
        private const val HOUR_OF_DAY = 9  // 오전 9시
        private const val MINUTE = 0
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * 매일 오전 9시 알림 예약 (N일 동안)
     */
    fun scheduleDailyAlarm(
        issueId: String,
        issueTitle: String,
        priority: String,
        days: Int,
        hour: Int  // 🆕 알림 시간 (0-23)
    ) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            // 종료 날짜 계산
            val endDate = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, days)
            }.timeInMillis

            // SharedPreferences에 정보 저장
            prefs.edit().apply {
                putString("${KEY_ISSUE_ID}${issueId}", issueId)
                putString("${KEY_ISSUE_TITLE}${issueId}", issueTitle)
                putLong("${KEY_END_DATE}${issueId}", endDate)
                putInt("${KEY_NOTIFICATION_HOUR}${issueId}", hour)  // 🆕 시간 저장
                apply()
            }

            // 🆕 다음 알림 시간 계산 (내일 설정한 시간)
            val calendar = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)  // 내일
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val intent = Intent(context, DailyIssueAlarmReceiver::class.java).apply {
                putExtra("issue_id", issueId)
                putExtra("issue_title", issueTitle)
                putExtra("priority", priority)
                putExtra("hour", hour)  // 🆕 시간 전달
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                issueId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                    Log.d(TAG, "🔔 알림 예약: $issueTitle, ${days}일간, 매일 ${hour}시")
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
                Log.d(TAG, "🔔 알림 예약: $issueTitle, ${days}일간, 매일 ${hour}시")
            }

        } catch (e: Exception) {
            Log.e(TAG, "알림 예약 실패", e)
        }
    }



    /**
     * 특정 이슈의 알림 취소
     */
    fun cancelAlarm(issueId: String) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, DailyIssueAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                issueId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pendingIntent)

            // SharedPreferences에서 삭제
            prefs.edit().apply {
                remove("${KEY_ISSUE_ID}${issueId}")
                remove("${KEY_ISSUE_TITLE}${issueId}")
                remove("${KEY_END_DATE}${issueId}")
                apply()
            }

            Log.d(TAG, "알림 취소 완료: $issueId")
        } catch (e: Exception) {
            Log.e(TAG, "알림 취소 실패", e)
        }
    }

    /**
     * 알림 기간이 만료되었는지 확인
     */
    fun isAlarmExpired(issueId: String): Boolean {
        val endDate = prefs.getLong("${KEY_END_DATE}${issueId}", 0L)
        return endDate > 0 && System.currentTimeMillis() > endDate
    }
}
