package com.example.monthlyevaluation.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val notificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val pinEnabled: Boolean = false,
    val pinHash: String? = null
)
