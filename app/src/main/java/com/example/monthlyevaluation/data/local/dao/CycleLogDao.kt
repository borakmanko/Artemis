package com.example.monthlyevaluation.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleLogDao {
    @Query("SELECT * FROM cycle_logs ORDER BY periodStartIso DESC")
    fun observeAll(): Flow<List<CycleLogEntity>>

    @Query("SELECT * FROM cycle_logs ORDER BY periodStartIso DESC")
    suspend fun getAllNow(): List<CycleLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: CycleLogEntity): Long

    @Query("SELECT * FROM cycle_logs WHERE periodStartIso = :startIso LIMIT 1")
    suspend fun getByStartDate(startIso: String): CycleLogEntity?

    @Query("DELETE FROM cycle_logs WHERE id = :id")
    suspend fun deleteById(id: Long)
}
