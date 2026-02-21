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

class MoodTodayWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        val db = Room.databaseBuilder(context, AppDatabase::class.java, "artemis.db")
            .fallbackToDestructiveMigration(true)
            .build()
        val today = LocalDate.now().toString()
        val moodToday = runBlocking { db.symptomLogDao().byDate(today)?.mood ?: "Not set" }

        appWidgetIds.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_mood_picker)
            views.setTextViewText(R.id.widget_mood_title, "Mood Today")
            views.setTextViewText(R.id.widget_mood_current, moodToday)
            bindMood(context, views, id, R.id.btn_mood_happy, "Happy 😊")
            bindMood(context, views, id, R.id.btn_mood_calm, "Calm 😌")
            bindMood(context, views, id, R.id.btn_mood_sad, "Sad 😢")
            bindMood(context, views, id, R.id.btn_mood_angry, "Angry 😠")
            bindMood(context, views, id, R.id.btn_mood_romantic, "Romantic 💕")
            appWidgetManager.updateAppWidget(id, views)
        }
        db.close()
    }

    private fun bindMood(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        viewId: Int,
        mood: String
    ) {
        val intent = Intent(context, WidgetActionReceiver::class.java).apply {
            action = WidgetActionReceiver.ACTION_SET_MOOD
            putExtra(WidgetActionReceiver.EXTRA_MOOD, mood)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            (appWidgetId.toString() + mood).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(viewId, pending)
    }
}
