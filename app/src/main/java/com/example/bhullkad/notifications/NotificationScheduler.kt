package com.example.bhullkad.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bhullkad.data.UserPreferences
import com.example.bhullkad.reset.ResetTimeCalculator
import kotlinx.coroutines.flow.first
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

class NotificationScheduler(
    context: Context,
    private val preferences: UserPreferences,
    private val now: () -> ZonedDateTime = { ZonedDateTime.now(ZoneId.systemDefault()) },
) {
    private val appContext = context.applicationContext
    private val workManager: WorkManager
        get() = WorkManager.getInstance(appContext)

    suspend fun syncTodoReminders(forceReplace: Boolean = false) {
        val enabled = preferences.todoRemindersEnabled.first()
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<PendingTodoReminderWorker>(
                TODO_REPEAT_INTERVAL_HOURS,
                TimeUnit.HOURS,
            )
                .addTag(TODO_REMINDER_WORK_NAME)
                .build()

            workManager.enqueueUniquePeriodicWork(
                TODO_REMINDER_WORK_NAME,
                if (forceReplace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        } else {
            workManager.cancelUniqueWork(TODO_REMINDER_WORK_NAME)
        }
    }

    suspend fun syncCalendarReminders(fromWorker: Boolean = false) {
        val enabled = preferences.calendarRemindersEnabled.first()
        if (enabled) {
            scheduleDailyCalendarReminder(fromWorker = fromWorker)
        } else {
            workManager.cancelUniqueWork(CALENDAR_REMINDER_WORK_NAME)
        }
    }

    fun scheduleDailyCalendarReminder(fromWorker: Boolean = false) {
        val current = now()
        var delayMillis = ResetTimeCalculator.delayUntilNext(
            current,
            CALENDAR_REMINDER_HOUR,
            CALENDAR_REMINDER_MINUTE,
        ).toMillis() + 1000L

        if (fromWorker && delayMillis < 60_000L) {
            delayMillis = ResetTimeCalculator.delayUntilNext(
                current.plusMinutes(2),
                CALENDAR_REMINDER_HOUR,
                CALENDAR_REMINDER_MINUTE,
            ).toMillis() + 1000L
        }

        val request = OneTimeWorkRequestBuilder<DailyCalendarReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .addTag(CALENDAR_REMINDER_WORK_NAME)
            .build()

        workManager.enqueueUniqueWork(
            CALENDAR_REMINDER_WORK_NAME,
            if (fromWorker) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    suspend fun syncAll() {
        syncTodoReminders()
        syncCalendarReminders()
    }

    companion object {
        const val TODO_REMINDER_WORK_NAME = "bhullkad_todo_reminder_periodic"
        const val CALENDAR_REMINDER_WORK_NAME = "bhullkad_calendar_daily_6am"
        const val TODO_REPEAT_INTERVAL_HOURS = 2L
        const val CALENDAR_REMINDER_HOUR = 6
        const val CALENDAR_REMINDER_MINUTE = 0
    }
}
