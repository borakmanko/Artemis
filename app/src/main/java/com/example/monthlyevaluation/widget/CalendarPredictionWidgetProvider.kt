package com.example.monthlyevaluation.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import androidx.room.Room
import com.example.monthlyevaluation.MainActivity
import com.example.monthlyevaluation.R
import com.example.monthlyevaluation.data.local.AppDatabase
import com.example.monthlyevaluation.domain.CycleCalculator
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.YearMonth

class CalendarPredictionWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)

        val db = Room.databaseBuilder(context, AppDatabase::class.java, "artemis.db")
            .fallbackToDestructiveMigration(true)
            .build()
        val profile = runBlocking { db.userProfileDao().getProfile() }
        val cycles = runBlocking { db.cycleLogDao().getAllNow() }
        val prediction = if (profile != null) {
            CycleCalculator.predict(cycles, profile.cycleLength, profile.periodLength)
        } else null
        val month = YearMonth.now()

        val periodDaysCsv = prediction?.predictedPeriods
            ?.flatMap { range ->
                generateSequence(range.start) { d ->
                    if (d < range.end) d.plusDays(1) else null
                }.toList()
            }
            ?.filter { it.year == month.year && it.monthValue == month.monthValue }
            ?.map { it.dayOfMonth }
            ?.distinct()
            ?.joinToString(",")
            .orEmpty()

        val fertileDaysCsv = prediction?.predictedFertileWindows
            ?.flatMap { range ->
                generateSequence(range.start) { d ->
                    if (d < range.end) d.plusDays(1) else null
                }.toList()
            }
            ?.filter { it.year == month.year && it.monthValue == month.monthValue }
            ?.map { it.dayOfMonth }
            ?.distinct()
            ?.joinToString(",")
            .orEmpty()

        val ovulationDaysCsv = prediction?.predictedOvulationDays
            ?.filter { it.year == month.year && it.monthValue == month.monthValue }
            ?.map { it.dayOfMonth }
            ?.distinct()
            ?.joinToString(",")
            .orEmpty()

        val summary = if (prediction == null) {
            "Set profile and one period start to begin predictions."
        } else {
            "Next: ${prediction.nextPeriodStart ?: "-"} | Ovulation: ${prediction.ovulationDay ?: "-"}"
        }

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_calendar_prediction)
            views.setTextViewText(R.id.widget_calendar_title, "Artemis Calendar")
            views.setTextViewText(
                R.id.widget_calendar_month,
                month.month.name.lowercase().replaceFirstChar(Char::titlecase) + " " + month.year
            )
            views.setTextViewText(R.id.widget_calendar_summary, summary)

            val serviceIntent = Intent(context, CalendarGridRemoteViewsService::class.java).apply {
                putExtra(CalendarGridRemoteViewsFactory.EXTRA_YEAR, month.year)
                putExtra(CalendarGridRemoteViewsFactory.EXTRA_MONTH, month.monthValue)
                putExtra(CalendarGridRemoteViewsFactory.EXTRA_PERIOD_DAYS, periodDaysCsv)
                putExtra(CalendarGridRemoteViewsFactory.EXTRA_FERTILE_DAYS, fertileDaysCsv)
                putExtra(CalendarGridRemoteViewsFactory.EXTRA_OVULATION_DAYS, ovulationDaysCsv)
                data = Uri.parse("artemis://calendar/$widgetId/${LocalDate.now()}")
            }
            views.setRemoteAdapter(R.id.widget_calendar_grid_view, serviceIntent)

            val launchIntent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(
                context,
                widgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_calendar_root, pending)
            appWidgetManager.updateAppWidget(widgetId, views)
            appWidgetManager.notifyAppWidgetViewDataChanged(widgetId, R.id.widget_calendar_grid_view)
        }
        db.close()
    }
}
