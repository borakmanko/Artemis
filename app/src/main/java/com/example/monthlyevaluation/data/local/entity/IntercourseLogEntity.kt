package com.example.monthlyevaluation.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "intercourse_logs",
    indices = [Index(value = ["dateIso"], unique = true)]
)
data class IntercourseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val isProtected: Boolean
)
