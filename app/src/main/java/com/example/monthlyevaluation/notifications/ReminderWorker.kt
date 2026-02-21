package com.example.monthlyevaluation.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        NotificationHelper.ensureChannel(applicationContext)
        NotificationHelper.show(
            context = applicationContext,
            title = inputData.getString("title") ?: "Artemis",
            message = inputData.getString("message") ?: "Gentle reminder 💕",
            id = inputData.getInt("id", 1)
        )
        return Result.success()
    }
}
