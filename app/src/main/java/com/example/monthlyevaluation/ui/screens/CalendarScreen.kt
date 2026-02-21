package com.example.monthlyevaluation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.monthlyevaluation.data.local.entity.CycleLogEntity
import com.example.monthlyevaluation.data.local.entity.IntercourseLogEntity
import com.example.monthlyevaluation.data.local.entity.SymptomLogEntity
import com.example.monthlyevaluation.domain.CyclePrediction
import com.example.monthlyevaluation.ui.theme.FertilePink
import com.example.monthlyevaluation.ui.theme.OvulationPurple
import com.example.monthlyevaluation.ui.theme.PeriodRed
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    month: YearMonth,
    selectedDate: LocalDate,
    cycleLogs: List<CycleLogEntity>,
    intercourseLogs: List<IntercourseLogEntity>,
    symptomLogs: List<SymptomLogEntity>,
    prediction: CyclePrediction,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onLongPressDate: (LocalDate) -> Unit
) {
    val monthDays = buildMonthDays(month)
    val intercourseDates = intercourseLogs.associateBy { it.dateIso }
    val insight = insightForDate(selectedDate, cycleLogs, prediction)
    val symptom = symptomLogs.find { it.dateIso == selectedDate.toString() }
    val intercourse = intercourseLogs.find { it.dateIso == selectedDate.toString() }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month")
                }
                Text("${month.month.name.lowercase().replaceFirstChar(Char::titlecase)} ${month.year}")
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next month")
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DayOfWeek.entries.forEach {
                    Text(
                        text = it.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                userScrollEnabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                items(monthDays) { day ->
                    if (day == null) {
                        Box(modifier = Modifier.aspectRatio(1f))
                    } else {
                        val dateIso = day.toString()
                        val dayColor = dayColor(day, cycleLogs, prediction)
                        val isSelected = day == selectedDate
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f) else dayColor)
                                .pointerInput(day) {
                                    detectTapGestures(
                                        onTap = { onSelectDate(day) },
                                        onLongPress = { onLongPressDate(day) }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(day.dayOfMonth.toString())
                                if (intercourseDates.containsKey(dateIso)) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = "Intercourse logged",
                                        tint = Color(0xFFD81B60)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(insight.title, style = MaterialTheme.typography.titleLarge)
                    Text(insight.subtitle, style = MaterialTheme.typography.titleMedium)
                    Text(insight.meaning)
                    Text("Suggested care: ${insight.action}")
                    Text("Tip: Long-press any date to edit day logs.")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Logged on ${selectedDate}", style = MaterialTheme.typography.titleMedium)
                    if (symptom == null && intercourse == null) {
                        Text("No logs for this day yet.")
                    } else {
                        symptom?.let {
                            Text("Mood: ${it.mood}")
                            Text("Flow intensity: ${it.flowIntensity}")
                            Text("Pain meter: ${it.painLevel}/10")
                            Text("Food craving: ${if (it.foodCraving.isBlank()) "None" else it.foodCraving}")
                        }
                        intercourse?.let {
                            val sexType = if (it.isProtected) "Protected sex" else "Unprotected sex"
                            Text("Intercourse: $sexType")
                        }
                    }
                }
            }
        }
    }
}

private data class CalendarInsight(
    val title: String,
    val subtitle: String,
    val meaning: String,
    val action: String
)

private fun insightForDate(
    day: LocalDate,
    cycleLogs: List<CycleLogEntity>,
    prediction: CyclePrediction
): CalendarInsight {
    val inActualPeriod = cycleLogs.any {
        val start = LocalDate.parse(it.periodStartIso)
        val end = LocalDate.parse(it.periodEndIso)
        !day.isBefore(start) && !day.isAfter(end)
    }
    val inPredictedPeriod = prediction.predictedPeriods.any { !day.isBefore(it.start) && !day.isAfter(it.end) }
    val inFertileWindow = prediction.predictedFertileWindows.any { !day.isBefore(it.start) && !day.isAfter(it.end) }
    val isOvulation = day in prediction.predictedOvulationDays

    return when {
        inActualPeriod || inPredictedPeriod -> CalendarInsight(
            title = "Period",
            subtitle = "You are in your period window.",
            meaning = "Energy can dip and cramps or mood changes are common.",
            action = "Hydrate, rest, and track symptoms. Use heat for cramps if needed."
        )
        isOvulation -> CalendarInsight(
            title = "Ovulating",
            subtitle = "You are ovulating.",
            meaning = "Fertility is high and hormone shifts can affect mood and body temperature.",
            action = "If avoiding pregnancy, prioritize protection. Track cervical and mood changes."
        )
        inFertileWindow -> CalendarInsight(
            title = "Fertile",
            subtitle = "You are more likely to get pregnant.",
            meaning = "This is your fertile window leading up to ovulation.",
            action = "Use protection consistently if needed, and note physical symptoms."
        )
        else -> CalendarInsight(
            title = "Low fertility day",
            subtitle = "No special cycle event predicted.",
            meaning = "This day is outside predicted fertile and period windows.",
            action = "Keep logging mood and symptoms to improve pattern awareness."
        )
    }
}

private fun buildMonthDays(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val offset = (first.dayOfWeek.value % 7)
    val daysInMonth = month.lengthOfMonth()
    val list = mutableListOf<LocalDate?>()
    repeat(offset) { list.add(null) }
    for (d in 1..daysInMonth) {
        list.add(month.atDay(d))
    }
    return list
}

private fun dayColor(
    day: LocalDate,
    cycleLogs: List<CycleLogEntity>,
    prediction: CyclePrediction
): Color {
    val inActualPeriod = cycleLogs.any {
        val start = LocalDate.parse(it.periodStartIso)
        val end = LocalDate.parse(it.periodEndIso)
        !day.isBefore(start) && !day.isAfter(end)
    }
    val inPredictedPeriod = prediction.predictedPeriods.any { !day.isBefore(it.start) && !day.isAfter(it.end) }
    val inFertileWindow = prediction.predictedFertileWindows.any { !day.isBefore(it.start) && !day.isAfter(it.end) }

    if (inActualPeriod || inPredictedPeriod) return PeriodRed
    if (day in prediction.predictedOvulationDays) return OvulationPurple
    if (inFertileWindow) return FertilePink
    return Color.Transparent
}
