package com.example.monthlyevaluation.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class NotificationScheduler(
    private val context: Context
) {
    private val workManager = WorkManager.getInstance(context)

    fun scheduleCycleReminders(
        nextPeriodStart: LocalDate?,
        ovulationDay: LocalDate?
    ) {
        workManager.cancelAllWorkByTag("cycle_reminders")
        scheduleOneTime(
            date = nextPeriodStart?.minusDays(2),
            title = "Artemis",
            message = "Your period is expected in 2 days 🌸",
            id = 1001
        )
        scheduleOneTime(
            date = ovulationDay,
            title = "Artemis",
            message = "Today is your estimated ovulation day 💜",
            id = 1002
        )
    }

    fun scheduleBackupReminder(enabled: Boolean) {
        workManager.cancelUniqueWork("backup_reminder")
        if (!enabled) return
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(30, TimeUnit.DAYS)
            .setInputData(
                workDataOf(
                    "title" to "Artemis",
                    "message" to "It's time to create your Artemis backup 💕",
                    "id" to 2001
                )
            )
            .addTag("backup_reminder")
            .build()
        workManager.enqueueUniquePeriodicWork(
            "backup_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun scheduleOneTime(date: LocalDate?, title: String, message: String, id: Int) {
        if (date == null || date.isBefore(LocalDate.now())) return
        val delay = Duration.between(LocalDateTime.now(), date.atStartOfDay()).toMillis()
            .coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    "title" to title,
                    "message" to message,
                    "id" to id
                )
            )
            .addTag("cycle_reminders")
            .build()
        workManager.enqueue(request)
    }
}
