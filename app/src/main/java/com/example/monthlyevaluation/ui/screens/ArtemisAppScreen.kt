package com.example.monthlyevaluation.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.monthlyevaluation.ui.viewmodel.ArtemisUiState
import com.example.monthlyevaluation.ui.viewmodel.ArtemisViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private enum class Tab { DASHBOARD, CALENDAR, DAY_LOG, SETTINGS }

@Composable
fun ArtemisAppScreen(
    viewModel: ArtemisViewModel,
    state: ArtemisUiState
) {
    if (state.profile == null) {
        OnboardingScreen(onSave = viewModel::saveProfile)
        return
    }

    if (!state.unlocked) {
        PinScreen(onSubmit = viewModel::tryUnlock)
        return
    }

    var tab by rememberSaveable { mutableStateOf(Tab.DASHBOARD) }
    var selectedMonth by rememberSaveable { mutableStateOf(YearMonth.now()) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var reloadTick by rememberSaveable { mutableStateOf(0) }
    var showAffirmationLoading by rememberSaveable { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) scope.launch { viewModel.exportBackup(uri) }
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) scope.launch { viewModel.importBackup(uri) }
    }

    LaunchedEffect(Unit) {
        showAffirmationLoading = true
        delay(5_000)
        showAffirmationLoading = false
    }

    if (showAffirmationLoading) {
        AffirmationLoadingScreen(affirmation = state.affirmation)
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == Tab.DASHBOARD,
                    onClick = { tab = Tab.DASHBOARD },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = tab == Tab.CALENDAR,
                    onClick = { tab = Tab.CALENDAR },
                    icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar") },
                    label = { Text("Calendar") }
                )
                NavigationBarItem(
                    selected = tab == Tab.DAY_LOG,
                    onClick = { tab = Tab.DAY_LOG },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = "Log Day") },
                    label = { Text("Log Day") }
                )
                NavigationBarItem(
                    selected = tab == Tab.SETTINGS,
                    onClick = { tab = Tab.SETTINGS },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        }
    ) { inner ->
        Box(modifier = Modifier.padding(inner)) {
            PullToReloadContainer(
                onReload = { reloadTick += 1 }
            ) {
                key(reloadTick, tab) {
                    when (tab) {
                        Tab.DASHBOARD -> DashboardScreen(
                            state = state,
                            togetherDays = viewModel.togetherDays(),
                            onMarkPeriodToday = viewModel::markPeriodStartedToday,
                            onUndoMarkPeriodToday = viewModel::undoMarkPeriodToday
                        )
                        Tab.CALENDAR -> CalendarScreen(
                            month = selectedMonth,
                            selectedDate = selectedDate,
                            cycleLogs = state.cycleLogs,
                            intercourseLogs = state.intercourseLogs,
                            symptomLogs = state.symptomLogs,
                            prediction = state.cyclePrediction,
                            onPrevMonth = { selectedMonth = selectedMonth.minusMonths(1) },
                            onNextMonth = { selectedMonth = selectedMonth.plusMonths(1) },
                            onSelectDate = { selectedDate = it },
                            onLongPressDate = {
                                selectedDate = it
                                tab = Tab.DAY_LOG
                            }
                        )
                        Tab.DAY_LOG -> DayLogScreen(
                            selectedDate = selectedDate,
                            intercourseLogs = state.intercourseLogs,
                            symptomLogs = state.symptomLogs,
                            onSaveIntercourse = viewModel::saveIntercourseLog,
                            onSaveSymptoms = viewModel::saveSymptomLog
                        )
                        Tab.SETTINGS -> SettingsScreen(
                            state = state,
                            onToggleNotifications = { viewModel.updateSettings(notificationsEnabled = it) },
                            onToggleDarkMode = { viewModel.updateSettings(darkModeEnabled = it) },
                            onSetPin = viewModel::savePin,
                            onDisablePin = viewModel::disablePin,
                            onExport = {
                                val fileName = "Artemis_Backup_${LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)}.json"
                                exportLauncher.launch(fileName)
                            },
                            onImport = { importLauncher.launch(arrayOf("application/json")) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun PullToReloadContainer(
    onReload: () -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    var refreshing by rememberSaveable { mutableStateOf(false) }
    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing,
        onRefresh = {
            scope.launch {
                refreshing = true
                onReload()
                delay(600)
                refreshing = false
            }
        }
    )

    Box(
        modifier = Modifier.pullRefresh(pullRefreshState)
    ) {
        content()
        PullRefreshIndicator(
            refreshing = refreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
