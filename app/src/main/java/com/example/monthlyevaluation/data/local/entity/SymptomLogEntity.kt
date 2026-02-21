package com.example.monthlyevaluation.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "symptom_logs",
    indices = [Index(value = ["dateIso"], unique = true)]
)
data class SymptomLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val cramps: Boolean,
    val mood: String,
    val headache: Boolean,
    val flowIntensity: String,
    val foodCraving: String,
    val painLevel: Int
)
