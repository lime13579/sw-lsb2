package com.example.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import java.util.Calendar
class DailyIssueAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val issueId = intent.getStringExtra("issue_id") ?: return
        val issueTitle = intent.getStringExtra("issue_title") ?: "이슈"
        val priority = intent.getStringExtra("priority") ?: "NORMAL"

        Log.d("DailyIssueAlarm", "✅ 알림 수신됨: $issueTitle")

        // 수동으로 인스턴스 생성
        val notificationManager = IssueNotificationManager(context)
        val alarmManager = DailyIssueAlarmManager(context)

        // 알림 기간이 만료되었는지 확인
        if (alarmManager.isAlarmExpired(issueId)) {
            Log.d("DailyIssueAlarm", "⏰ 알림 기간 만료 - 취소: $issueId")
            alarmManager.cancelAlarm(issueId)
            return
        }

        // 알림 표시
        notificationManager.showDailyIssueReminder(
            issueId = issueId,
            issueTitle = issueTitle,
            priority = mapStringToPriority(priority)
        )

        // 🆕 다음 알람 예약 (10초 후 - 테스트용)
        scheduleNextAlarm(context, issueId, issueTitle, priority)
    }

    private fun scheduleNextAlarm(
        context: Context,
        issueId: String,
        issueTitle: String,
        priority: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val dailyAlarmManager = DailyIssueAlarmManager(context)

        // 🆕 저장된 시간 가져오기
        val prefs = context.getSharedPreferences("issue_alarm_prefs", Context.MODE_PRIVATE)
        val hour = prefs.getInt("notification_hour_${issueId}", 9)  // 기본 9시

        // 🆕 내일 같은 시간으로 예약
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val intent = Intent(context, DailyIssueAlarmReceiver::class.java).apply {
            putExtra("issue_id", issueId)
            putExtra("issue_title", issueTitle)
            putExtra("priority", priority)
            putExtra("hour", hour)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            issueId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )

        Log.d("DailyIssueAlarm", "🔄 다음 알람 예약: 내일 ${hour}시")
    }
    private fun mapStringToPriority(priority: String): com.example.domain.model.issue.IssuePriority {
        return when (priority) {
            "CRITICAL" -> com.example.domain.model.issue.IssuePriority.CRITICAL
            "HIGH" -> com.example.domain.model.issue.IssuePriority.HIGH
            "LOW" -> com.example.domain.model.issue.IssuePriority.LOW
            else -> com.example.domain.model.issue.IssuePriority.NORMAL
        }
    }
}
