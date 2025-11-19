package com.example.data.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.domain.model.issue.IssuePriority
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IssueNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val TAG = "IssueNotification"
        private const val CHANNEL_ID = "issue_notifications"
        private const val CHANNEL_NAME = "이슈 알림"
        private const val CHANNEL_DESCRIPTION = "새로운 이슈 생성 및 업데이트 알림"

        private fun getNotificationId(issueId: String): Int {
            return issueId.hashCode()
        }
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    // 🆕 앱의 리소스에서 logo 아이콘 가져오기
    private fun getLogoIconRes(): Int {
        return try {
            val resources = context.resources
            val packageName = context.packageName
            // ui 모듈의 logo drawable 찾기
            resources.getIdentifier("logo", "drawable", packageName)
        } catch (e: Exception) {
            Log.e(TAG, "logo 아이콘을 찾을 수 없습니다. 기본 아이콘 사용", e)
            android.R.drawable.ic_dialog_info
        }
    }

    @SuppressLint("MissingPermission")
    fun showIssueCreatedNotification(
        issueId: String,
        issueTitle: String,
        priority: IssuePriority,
        projectName: String? = null
    ) {
        if (!hasNotificationPermission()) {
            Log.w(TAG, "알림 권한이 없습니다. 설정에서 알림을 허용해주세요.")
            return
        }

        val priorityText = when (priority) {
            IssuePriority.CRITICAL -> "🔴 긴급"
            IssuePriority.HIGH -> "🟠 높음"
            IssuePriority.NORMAL -> "🟡 보통"
            IssuePriority.LOW -> "🟢 낮음"
        }

        val title = "새로운 이슈가 생성되었습니다"
        val content = buildString {
            append("[$priorityText] $issueTitle")
            if (!projectName.isNullOrEmpty()) {
                append("\n프로젝트: $projectName")
            }
        }

        val intent = createIssueDetailIntent(issueId)
        val pendingIntent = PendingIntent.getActivity(
            context,
            getNotificationId(issueId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(getLogoIconRes())  // 🆕 logo.png 사용!
            .setContentTitle(title)
            .setContentText("[$priorityText] $issueTitle")
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(getNotificationPriority(priority))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                getNotificationId(issueId),
                notification
            )
            Log.d(TAG, "알림 표시 성공: $issueTitle")
        } catch (e: SecurityException) {
            Log.e(TAG, "알림 표시 실패: SecurityException", e)
        } catch (e: Exception) {
            Log.e(TAG, "알림 표시 실패", e)
        }
    }

    private fun getNotificationPriority(priority: IssuePriority): Int {
        return when (priority) {
            IssuePriority.CRITICAL -> NotificationCompat.PRIORITY_MAX
            IssuePriority.HIGH -> NotificationCompat.PRIORITY_HIGH
            IssuePriority.NORMAL -> NotificationCompat.PRIORITY_DEFAULT
            IssuePriority.LOW -> NotificationCompat.PRIORITY_LOW
        }
    }

    private fun createIssueDetailIntent(issueId: String): Intent {
        val intent = Intent(context, Class.forName("com.example.myapplication.MainActivity"))
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        intent.putExtra("issue_id", issueId)
        intent.putExtra("navigate_to", "issue_detail")
        return intent
    }

    fun cancelNotification(issueId: String) {
        try {
            NotificationManagerCompat.from(context).cancel(getNotificationId(issueId))
        } catch (e: Exception) {
            Log.e(TAG, "알림 취소 실패", e)
        }
    }

    @SuppressLint("MissingPermission")
    fun showDailyIssueReminder(
        issueId: String,
        issueTitle: String,
        priority: IssuePriority
    ) {
        if (!hasNotificationPermission()) {
            Log.w(TAG, "알림 권한이 없습니다")
            return
        }

        val priorityText = when (priority) {
            IssuePriority.CRITICAL -> "🔴 긴급"
            IssuePriority.HIGH -> "🟠 높음"
            IssuePriority.NORMAL -> "🟡 보통"
            IssuePriority.LOW -> "🟢 낮음"
        }

        val title = "🔔 이슈 리마인더"
        val content = "[$priorityText] $issueTitle\n진행 중인 이슈를 확인하세요!"

        val intent = createIssueDetailIntent(issueId)
        val pendingIntent = PendingIntent.getActivity(
            context,
            issueId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(getLogoIconRes())  // 🆕 logo.png 사용!
            .setContentTitle(title)
            .setContentText("[$priorityText] $issueTitle")
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                issueId.hashCode() + 1000,
                notification
            )
            Log.d(TAG, "매일 알림 표시 성공: $issueTitle")
        } catch (e: Exception) {
            Log.e(TAG, "매일 알림 표시 실패", e)
        }
    }

    fun cancelAllNotifications() {
        try {
            NotificationManagerCompat.from(context).cancelAll()
        } catch (e: Exception) {
            Log.e(TAG, "모든 알림 취소 실패", e)
        }
    }
}
