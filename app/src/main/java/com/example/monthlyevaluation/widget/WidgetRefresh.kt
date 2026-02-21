package com.example.monthlyevaluation.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object WidgetRefresh {
    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        refresh(context, manager, CalendarPredictionWidgetProvider::class.java)
        refresh(context, manager, MoodTodayWidgetProvider::class.java)
        refresh(context, manager, PeriodPainWidgetProvider::class.java)
    }

    private fun refresh(
        context: Context,
        manager: AppWidgetManager,
        cls: Class<*>
    ) {
        val ids = manager.getAppWidgetIds(ComponentName(context, cls))
        if (ids.isNotEmpty()) {
            val intent = Intent(context, cls).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }
}
