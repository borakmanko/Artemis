package com.example.monthlyevaluation.backup

import com.example.monthlyevaluation.data.local.entity.AppSettingsEntity
import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import com.example.monthlyevaluation.data.local.entity.IntercourseLogEntity
import com.example.monthlyevaluation.data.local.entity.SymptomLogEntity
import com.example.monthlyevaluation.data.local.entity.UserProfileEntity

data class ArtemisBackup(
    val profile: UserProfileEntity?,
    val cycleLogs: List<CycleLogEntity>,
    val intercourseLogs: List<IntercourseLogEntity>,
    val symptomLogs: List<SymptomLogEntity>,
    val settings: AppSettingsEntity?
)
