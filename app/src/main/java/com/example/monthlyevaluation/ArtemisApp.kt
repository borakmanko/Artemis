package com.example.monthlyevaluation

import android.app.Application
import androidx.room.Room
import com.example.monthlyevaluation.data.local.AppDatabase
import com.example.monthlyevaluation.data.repo.ArtemisRepository
import com.example.monthlyevaluation.notifications.NotificationHelper

class ArtemisApp : Application() {
    lateinit var database: AppDatabase
    lateinit var repository: ArtemisRepository

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "artemis.db"
        )
            .fallbackToDestructiveMigration(true)
            .build()
        repository = ArtemisRepository(database)
        NotificationHelper.ensureChannel(this)
    }
}
