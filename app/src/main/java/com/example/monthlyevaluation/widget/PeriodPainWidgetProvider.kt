package com.example.monthlyevaluation.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.room.Room
import com.example.monthlyevaluation.R
import com.example.monthlyevaluation.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

class PeriodPainWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        val db = Room.databaseBuilder(context, AppDatabase::class.java, "artemis.db")
            .fallbackToDestructiveMigration(true)
            .build()
        val today = LocalDate.now().toString()
        val periodToday = runBlocking { db.cycleLogDao().getByStartDate(today) != null }
        val painLevel = runBlocking { db.symptomLogDao().byDate(today)?.painLevel ?: 0 }

        appWidgetIds.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_period_pain)
            views.setTextViewText(R.id.widget_period_title, "Period + Pain Today")
            views.setTextViewText(R.id.widget_period_status, if (periodToday) "Period started today: Yes" else "Period started today: No")
            views.setTextViewText(R.id.widget_pain_level, "Pain: $painLevel/10")

            views.setOnClickPendingIntent(R.id.btn_toggle_period, actionPending(context, id, WidgetActionReceiver.ACTION_TOGGLE_PERIOD))
            views.setOnClickPendingIntent(R.id.btn_pain_minus, actionPending(context, id + 1_000, WidgetActionReceiver.ACTION_PAIN_DEC))
            views.setOnClickPendingIntent(R.id.btn_pain_plus, actionPending(context, id + 2_000, WidgetActionReceiver.ACTION_PAIN_INC))
            appWidgetManager.updateAppWidget(id, views)
        }
        db.close()
    }

    private fun actionPending(context: Context, requestCode: Int, action: String): PendingIntent {
        val intent = Intent(context, WidgetActionReceiver::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
