package com.example.monthlyevaluation.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.monthlyevaluation.data.local.dao.AppSettingsDao
import com.example.monthlyevaluation.data.local.dao.CycleLogDao
import com.example.monthlyevaluation.data.local.dao.IntercourseLogDao
import com.example.monthlyevaluation.data.local.dao.SymptomLogDao
import com.example.monthlyevaluation.data.local.dao.UserProfileDao
import com.example.monthlyevaluation.data.local.entity.AppSettingsEntity
import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import com.example.monthlyevaluation.data.local.entity.IntercourseLogEntity
import com.example.monthlyevaluation.data.local.entity.SymptomLogEntity
import com.example.monthlyevaluation.data.local.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        CycleLogEntity::class,
        IntercourseLogEntity::class,
        SymptomLogEntity::class,
        AppSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun cycleLogDao(): CycleLogDao
    abstract fun intercourseLogDao(): IntercourseLogDao
    abstract fun symptomLogDao(): SymptomLogDao
    abstract fun appSettingsDao(): AppSettingsDao
}
