package com.example.monthlyevaluation.data.repo

import androidx.room.withTransaction
import com.example.monthlyevaluation.backup.ArtemisBackup
import com.example.monthlyevaluation.data.local.AppDatabase
import com.example.monthlyevaluation.data.local.entity.AppSettingsEntity
import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import com.example.monthlyevaluation.data.local.entity.IntercourseLogEntity
import com.example.monthlyevaluation.data.local.entity.SymptomLogEntity
import com.example.monthlyevaluation.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

class ArtemisRepository(
    private val db: AppDatabase
) {
    val profile: Flow<UserProfileEntity?> = db.userProfileDao().observeProfile()
    val cycleLogs: Flow<List<CycleLogEntity>> = db.cycleLogDao().observeAll()
    val intercourseLogs: Flow<List<IntercourseLogEntity>> = db.intercourseLogDao().observeAll()
    val symptomLogs: Flow<List<SymptomLogEntity>> = db.symptomLogDao().observeAll()
    val settings: Flow<AppSettingsEntity?> = db.appSettingsDao().observe()

    suspend fun saveProfile(profile: UserProfileEntity) = db.userProfileDao().upsert(profile)
    suspend fun addCycleLog(log: CycleLogEntity): Long = db.cycleLogDao().insert(log)
    suspend fun getCycleByStartDate(startIso: String): CycleLogEntity? = db.cycleLogDao().getByStartDate(startIso)
    suspend fun deleteCycleById(id: Long) = db.cycleLogDao().deleteById(id)
    suspend fun saveIntercourseLog(log: IntercourseLogEntity) = db.intercourseLogDao().upsert(log)
    suspend fun saveSymptomLog(log: SymptomLogEntity) = db.symptomLogDao().upsert(log)
    suspend fun saveSettings(settings: AppSettingsEntity) = db.appSettingsDao().upsert(settings)

    suspend fun restoreBackup(backup: ArtemisBackup) {
        db.withTransaction {
            db.clearAllTables()
            backup.profile?.let { db.userProfileDao().upsert(it.copy(id = 1)) }
            backup.cycleLogs.forEach { db.cycleLogDao().insert(it.copy(id = 0)) }
            backup.intercourseLogs.forEach { db.intercourseLogDao().upsert(it.copy(id = 0)) }
            backup.symptomLogs.forEach { db.symptomLogDao().upsert(it.copy(id = 0)) }
            backup.settings?.let { db.appSettingsDao().upsert(it.copy(id = 1)) }
        }
    }
}
