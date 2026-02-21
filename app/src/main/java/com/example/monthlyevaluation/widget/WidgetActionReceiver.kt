package com.example.monthlyevaluation.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.room.Room
import com.example.monthlyevaluation.data.local.AppDatabase
import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import com.example.monthlyevaluation.data.local.entity.SymptomLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class WidgetActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val db = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "artemis.db"
            ).fallbackToDestructiveMigration(true).build()
            val today = LocalDate.now().toString()

            when (intent.action) {
                ACTION_SET_MOOD -> {
                    val mood = intent.getStringExtra(EXTRA_MOOD) ?: return@launch
                    val existing = db.symptomLogDao().byDate(today)
                    db.symptomLogDao().upsert(
                        SymptomLogEntity(
                            id = existing?.id ?: 0,
                            dateIso = today,
                            cramps = existing?.cramps ?: false,
                            mood = mood,
                            headache = existing?.headache ?: false,
                            flowIntensity = existing?.flowIntensity ?: "Low 🌿",
                            foodCraving = existing?.foodCraving ?: "",
                            painLevel = existing?.painLevel ?: 0
                        )
                    )
                }

                ACTION_PAIN_INC, ACTION_PAIN_DEC -> {
                    val existing = db.symptomLogDao().byDate(today)
                    val current = existing?.painLevel ?: 0
                    val next = if (intent.action == ACTION_PAIN_INC) {
                        (current + 1).coerceAtMost(10)
                    } else {
                        (current - 1).coerceAtLeast(0)
                    }
                    db.symptomLogDao().upsert(
                        SymptomLogEntity(
                            id = existing?.id ?: 0,
                            dateIso = today,
                            cramps = existing?.cramps ?: false,
                            mood = existing?.mood ?: "Neutral 😐",
                            headache = existing?.headache ?: false,
                            flowIntensity = existing?.flowIntensity ?: "Low 🌿",
                            foodCraving = existing?.foodCraving ?: "",
                            painLevel = next
                        )
                    )
                }

                ACTION_TOGGLE_PERIOD -> {
                    val existingPeriod = db.cycleLogDao().getByStartDate(today)
                    if (existingPeriod != null) {
                        db.cycleLogDao().deleteById(existingPeriod.id)
                    } else {
                        val profile = db.userProfileDao().getProfile()
                        val periodLength = (profile?.periodLength ?: 5).coerceAtLeast(2)
                        val end = LocalDate.now().plusDays((periodLength - 1).toLong()).toString()
                        db.cycleLogDao().insert(
                            CycleLogEntity(
                                periodStartIso = today,
                                periodEndIso = end
                            )
                        )
                    }
                }
            }
            db.close()
            WidgetRefresh.refreshAll(context)
            pendingResult.finish()
        }
    }

    companion object {
        const val ACTION_SET_MOOD = "com.example.monthlyevaluation.widget.SET_MOOD"
        const val ACTION_PAIN_INC = "com.example.monthlyevaluation.widget.PAIN_INC"
        const val ACTION_PAIN_DEC = "com.example.monthlyevaluation.widget.PAIN_DEC"
        const val ACTION_TOGGLE_PERIOD = "com.example.monthlyevaluation.widget.TOGGLE_PERIOD"
        const val EXTRA_MOOD = "extra_mood"
    }
}
