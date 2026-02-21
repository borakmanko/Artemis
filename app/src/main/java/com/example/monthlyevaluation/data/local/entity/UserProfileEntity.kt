package com.example.monthlyevaluation.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val birthdayIso: String?,
    val cycleLength: Int = 28,
    val periodLength: Int = 5,
    val anniversaryIso: String?
)
