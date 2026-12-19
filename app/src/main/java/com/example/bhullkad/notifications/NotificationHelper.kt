package com.example.bhullkad.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.bhullkad.MainActivity
import com.example.bhullkad.R

object NotificationHelper {

    const val CHANNEL_TODO_ID = "bhullkad_todo_reminders"
    const val CHANNEL_CALENDAR_ID = "bhullkad_calendar_events"

    const val NOTIFICATION_ID_TODO = 1001
    const val NOTIFICATION_ID_CALENDAR = 1002
    const val NOTIFICATION_ID_TEST = 1003

    const val EXTRA_TARGET_TAB = "extra_target_tab"
    const val TAB_TODO = "todo"
    const val TAB_CALENDAR = "calendar"
    const val TAB_NOTES = "notes"

    private const val REQUEST_CODE_TODO = 2001
    private const val REQUEST_CODE_CALENDAR = 2002
    private const val REQUEST_CODE_TEST = 2003

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val todoChannel = NotificationChannel(
                CHANNEL_TODO_ID,
                "To-Do Reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Periodic reminders when you have pending To-Do tasks"
            }

            val calendarChannel = NotificationChannel(
                CHANNEL_CALENDAR_ID,
                "Calendar Events",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Daily 6:00 AM summary of events scheduled for today"
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(todoChannel)
            manager.createNotificationChannel(calendarChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun buildTabPendingIntent(
        context: Context,
        targetTab: String,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, targetTab)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    @SuppressLint("MissingPermission")
    fun showPendingTasksNotification(context: Context) {
        if (!hasNotificationPermission(context)) return

        createNotificationChannels(context)
        val pendingIntent = buildTabPendingIntent(context, TAB_TODO, REQUEST_CODE_TODO)

        val notification = NotificationCompat.Builder(context, CHANNEL_TODO_ID)
            .setSmallIcon(R.drawable.ic_stat_todo)
            .setContentTitle("Pending Tasks")
            .setContentText("You have things left to-do")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_TODO, notification)
    }

    @SuppressLint("MissingPermission")
    fun showTodayEventsNotification(context: Context, eventTitles: List<String>) {
        if (eventTitles.isEmpty() || !hasNotificationPermission(context)) return

        createNotificationChannels(context)
        val pendingIntent = buildTabPendingIntent(context, TAB_CALENDAR, REQUEST_CODE_CALENDAR)

        val shortText = if (eventTitles.size == 1) {
            eventTitles.first()
        } else {
            eventTitles.joinToString(", ")
        }
        val expandedText = if (eventTitles.size == 1) {
            eventTitles.first()
        } else {
            eventTitles.joinToString("\n") { "• $it" }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_CALENDAR_ID)
            .setSmallIcon(R.drawable.ic_stat_calendar)
            .setContentTitle("Today's Events")
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_CALENDAR, notification)
    }

    @SuppressLint("MissingPermission")
    fun showTestNotification(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false

        createNotificationChannels(context)
        val pendingIntent = buildTabPendingIntent(context, TAB_TODO, REQUEST_CODE_TEST)

        val notification = NotificationCompat.Builder(context, CHANNEL_TODO_ID)
            .setSmallIcon(R.drawable.ic_stat_todo)
            .setContentTitle("Bhulakad Test Notification")
            .setContentText("Notifications are set up and working properly!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_TEST, notification)
        return true
    }
}
