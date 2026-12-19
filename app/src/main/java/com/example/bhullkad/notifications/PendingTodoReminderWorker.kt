package com.example.bhullkad.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bhullkad.BhullkadApp
import kotlinx.coroutines.flow.first
import java.time.ZoneId
import java.time.ZonedDateTime

class PendingTodoReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as BhullkadApp
        val prefs = app.preferences

        if (!prefs.todoRemindersEnabled.first()) {
            return Result.success()
        }

        if (prefs.quietHoursEnabled.first()) {
            val startHour = prefs.quietHoursStartHour.first()
            val startMinute = prefs.quietHoursStartMinute.first()
            val endHour = prefs.quietHoursEndHour.first()
            val endMinute = prefs.quietHoursEndMinute.first()
            val now = ZonedDateTime.now(ZoneId.systemDefault())

            if (QuietHoursCalculator.isWithinQuietHours(now, startHour, startMinute, endHour, endMinute)) {
                return Result.success()
            }
        }

        val pendingCount = app.taskRepository.countPending()
        if (pendingCount > 0) {
            NotificationHelper.showPendingTasksNotification(applicationContext)
        }

        return Result.success()
    }
}
