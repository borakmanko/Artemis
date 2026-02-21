package com.example.monthlyevaluation.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.monthlyevaluation.data.local.entity.IntercourseLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IntercourseLogDao {
    @Query("SELECT * FROM intercourse_logs")
    fun observeAll(): Flow<List<IntercourseLogEntity>>

    @Query("SELECT * FROM intercourse_logs WHERE dateIso = :dateIso LIMIT 1")
    suspend fun byDate(dateIso: String): IntercourseLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: IntercourseLogEntity)
}
