package com.example.monthlyevaluation.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.monthlyevaluation.ArtemisApp
import com.example.monthlyevaluation.backup.ArtemisBackup
import com.example.monthlyevaluation.backup.BackupManager
import com.example.monthlyevaluation.data.local.entity.AppSettingsEntity
import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import com.example.monthlyevaluation.data.local.entity.IntercourseLogEntity
import com.example.monthlyevaluation.data.local.entity.SymptomLogEntity
import com.example.monthlyevaluation.data.local.entity.UserProfileEntity
import com.example.monthlyevaluation.domain.CycleCalculator
import com.example.monthlyevaluation.domain.CyclePrediction
import com.example.monthlyevaluation.notifications.NotificationScheduler
import com.example.monthlyevaluation.widget.WidgetRefresh
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ArtemisUiState(
    val profile: UserProfileEntity? = null,
    val cycleLogs: List<CycleLogEntity> = emptyList(),
    val intercourseLogs: List<IntercourseLogEntity> = emptyList(),
    val symptomLogs: List<SymptomLogEntity> = emptyList(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val cyclePrediction: CyclePrediction = CyclePrediction(null, null, null, null, null),
    val affirmation: String = "",
    val unlocked: Boolean = true,
    val canUndoPeriodToday: Boolean = false
)

class ArtemisViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as ArtemisApp).repository
    private val backupManager = BackupManager(app)
    private val notificationScheduler = NotificationScheduler(app)

    private val affirmations = listOf(
        "I love you, you are dear to me ❤️",
        "I am so proud of you 🌷",
        "You are stronger than you think 💕",
        "You are my favorite person 🌸",
        "You are beautiful inside and out ✨"
    )

    private val unlockState = MutableStateFlow(false)
    private val affirmationState = MutableStateFlow(affirmations.random())
    private val undoPeriodLogId = MutableStateFlow<Long?>(null)

    private data class DbSnapshot(
        val profile: UserProfileEntity?,
        val cycleLogs: List<CycleLogEntity>,
        val intercourseLogs: List<IntercourseLogEntity>,
        val symptomLogs: List<SymptomLogEntity>,
        val settings: AppSettingsEntity
    )

    private val snapshotFlow = combine(
        repository.profile,
        repository.cycleLogs,
        repository.intercourseLogs,
        repository.symptomLogs,
        repository.settings
    ) { profile, cycleLogs, intercourseLogs, symptomLogs, settingsNullable ->
        DbSnapshot(
            profile = profile,
            cycleLogs = cycleLogs,
            intercourseLogs = intercourseLogs,
            symptomLogs = symptomLogs,
            settings = settingsNullable ?: AppSettingsEntity()
        )
    }

    val state: StateFlow<ArtemisUiState> = combine(
        snapshotFlow,
        unlockState,
        affirmationState,
        undoPeriodLogId
    ) { snapshot, unlocked, affirmation, undoId ->
        val prediction = snapshot.profile?.let {
            CycleCalculator.predict(snapshot.cycleLogs, it.cycleLength, it.periodLength)
        } ?: CyclePrediction(null, null, null, null, null)

        ArtemisUiState(
            profile = snapshot.profile,
            cycleLogs = snapshot.cycleLogs,
            intercourseLogs = snapshot.intercourseLogs,
            symptomLogs = snapshot.symptomLogs,
            settings = snapshot.settings,
            cyclePrediction = prediction,
            affirmation = affirmation,
            unlocked = !snapshot.settings.pinEnabled || unlocked,
            canUndoPeriodToday = undoId != null
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArtemisUiState())

    fun refreshAffirmation() {
        affirmationState.value = affirmations.random()
    }

    fun saveProfile(
        name: String,
        birthdayIso: String?,
        cycleLength: Int,
        periodLength: Int,
        anniversaryIso: String?
    ) {
        viewModelScope.launch {
            repository.saveProfile(
                UserProfileEntity(
                    name = name,
                    birthdayIso = birthdayIso,
                    cycleLength = cycleLength.coerceAtLeast(20),
                    periodLength = periodLength.coerceAtLeast(2),
                    anniversaryIso = anniversaryIso
                )
            )
            WidgetRefresh.refreshAll(getApplication())
            rescheduleNotifications()
        }
    }

    fun addCycleLog(startIso: String, endIso: String) {
        viewModelScope.launch {
            repository.addCycleLog(CycleLogEntity(periodStartIso = startIso, periodEndIso = endIso))
            undoPeriodLogId.value = null
            WidgetRefresh.refreshAll(getApplication())
            rescheduleNotifications()
        }
    }

    fun markPeriodStartedToday() {
        viewModelScope.launch {
            val profile = state.value.profile ?: return@launch
            val date = LocalDate.now()
            if (repository.getCycleByStartDate(date.toString()) != null) return@launch
            val end = date.plusDays((profile.periodLength.coerceAtLeast(2) - 1).toLong())
            val insertedId = repository.addCycleLog(
                CycleLogEntity(
                    periodStartIso = date.toString(),
                    periodEndIso = end.toString()
                )
            )
            undoPeriodLogId.value = insertedId
            WidgetRefresh.refreshAll(getApplication())
            rescheduleNotifications()
        }
    }

    fun undoMarkPeriodToday() {
        viewModelScope.launch {
            val id = undoPeriodLogId.value ?: return@launch
            repository.deleteCycleById(id)
            undoPeriodLogId.value = null
            WidgetRefresh.refreshAll(getApplication())
            rescheduleNotifications()
        }
    }

    fun saveIntercourseLog(dateIso: String, protected: Boolean) {
        viewModelScope.launch {
            repository.saveIntercourseLog(
                IntercourseLogEntity(dateIso = dateIso, isProtected = protected)
            )
        }
    }

    fun saveSymptomLog(
        dateIso: String,
        cramps: Boolean,
        mood: String,
        headache: Boolean,
        flowIntensity: String,
        foodCraving: String,
        painLevel: Int
    ) {
        viewModelScope.launch {
            repository.saveSymptomLog(
                SymptomLogEntity(
                    dateIso = dateIso,
                    cramps = cramps,
                    mood = mood,
                    headache = headache,
                    flowIntensity = flowIntensity,
                    foodCraving = foodCraving,
                    painLevel = painLevel.coerceIn(0, 10)
                )
            )
            if (dateIso == LocalDate.now().toString()) {
                WidgetRefresh.refreshAll(getApplication())
            }
        }
    }

    fun updateSettings(
        notificationsEnabled: Boolean = state.value.settings.notificationsEnabled,
        darkModeEnabled: Boolean = state.value.settings.darkModeEnabled,
        pinEnabled: Boolean = state.value.settings.pinEnabled,
        pinHash: String? = state.value.settings.pinHash
    ) {
        viewModelScope.launch {
            repository.saveSettings(
                AppSettingsEntity(
                    notificationsEnabled = notificationsEnabled,
                    darkModeEnabled = darkModeEnabled,
                    pinEnabled = pinEnabled,
                    pinHash = pinHash
                )
            )
            notificationScheduler.scheduleBackupReminder(notificationsEnabled)
            rescheduleNotifications()
        }
    }

    private suspend fun rescheduleNotifications() {
        val ui = state.value
        if (!ui.settings.notificationsEnabled) {
            notificationScheduler.scheduleCycleReminders(null, null)
            return
        }
        notificationScheduler.scheduleCycleReminders(
            nextPeriodStart = ui.cyclePrediction.nextPeriodStart,
            ovulationDay = ui.cyclePrediction.ovulationDay
        )
    }

    fun tryUnlock(pin: String): Boolean {
        val hash = hashPin(pin)
        val ok = hash == state.value.settings.pinHash
        if (ok) unlockState.value = true
        return ok
    }

    fun lockNow() {
        unlockState.value = false
    }

    fun savePin(pin: String) {
        updateSettings(
            pinEnabled = true,
            pinHash = hashPin(pin)
        )
    }

    fun disablePin() {
        updateSettings(pinEnabled = false, pinHash = null)
        unlockState.value = true
    }

    suspend fun exportBackup(uri: Uri) {
        val snapshot = state.value
        backupManager.exportToUri(
            uri,
            ArtemisBackup(
                profile = snapshot.profile,
                cycleLogs = snapshot.cycleLogs,
                intercourseLogs = snapshot.intercourseLogs,
                symptomLogs = snapshot.symptomLogs,
                settings = snapshot.settings
            )
        )
    }

    suspend fun importBackup(uri: Uri) {
        val backup = backupManager.importFromUri(uri)
        repository.restoreBackup(backup)
        refreshAffirmation()
        undoPeriodLogId.value = null
        rescheduleNotifications()
    }

    fun togetherDays(): Long? {
        val anniversary = state.value.profile?.anniversaryIso ?: return null
        return runCatching {
            ChronoUnit.DAYS.between(LocalDate.parse(anniversary), LocalDate.now())
        }.getOrNull()
    }

    private fun hashPin(pin: String): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(pin.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}
