package com.example.bhullkad.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bhullkad.BhullkadApp
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

class DailyCalendarReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as BhullkadApp
        val enabled = app.preferences.calendarRemindersEnabled.first()
        if (!enabled) {
            return Result.success()
        }

        try {
            val today = LocalDate.now(ZoneId.systemDefault()).toString()
            val events = app.calendarEventRepository.getEventsForDate(today)
            if (events.isNotEmpty()) {
                NotificationHelper.showTodayEventsNotification(
                    context = applicationContext,
                    eventTitles = events.map { it.title },
                )
            }
        } finally {
            app.notificationScheduler.scheduleDailyCalendarReminder(fromWorker = true)
        }

        return Result.success()
    }
}
