package com.example.monthlyevaluation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.monthlyevaluation.ui.theme.RoseAccent
import com.example.monthlyevaluation.ui.theme.RosePrimary
import com.example.monthlyevaluation.ui.theme.WhiteRose
import com.example.monthlyevaluation.ui.viewmodel.ArtemisUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: ArtemisUiState,
    togetherDays: Long?,
    onMarkPeriodToday: () -> Unit,
    onUndoMarkPeriodToday: () -> Unit
) {
    val format = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    val avgCycleLength = averageCycleLength(state)
    val avgPeriodLength = averagePeriodLength(state)
    val todayMood = state.symptomLogs.find { it.dateIso == LocalDate.now().toString() }?.mood ?: "Not logged today"
    val moodCounts = moodBreakdown(state)
    var flowRange by remember { mutableIntStateOf(0) } // 0 week, 1 month
    var painRange by remember { mutableIntStateOf(0) }
    var showCards by remember { mutableStateOf(false) }
    val flowSeries = if (flowRange == 0) flowSeries(state, 7) else flowSeries(state, 30)
    val painSeries = if (painRange == 0) painSeries(state, 7) else painSeries(state, 30)

    LaunchedEffect(Unit) { showCards = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Artemis", style = MaterialTheme.typography.displaySmall)
        Text("Cycle dashboard", style = MaterialTheme.typography.titleLarge)

        AnimatedVisibility(visible = showCards, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Hello ${state.profile?.name.orEmpty()} 🌷", style = MaterialTheme.typography.titleLarge)
                    Text("Mood today: $todayMood", style = MaterialTheme.typography.titleMedium)
                    Text("Next period: ${state.cyclePrediction.nextPeriodStart?.format(format) ?: "Not enough data"}")
                    Text("Ovulation: ${state.cyclePrediction.ovulationDay?.format(format) ?: "Not enough data"}")
                    Text(
                        "Fertile window: ${
                            if (state.cyclePrediction.fertileStart != null && state.cyclePrediction.fertileEnd != null) {
                                "${state.cyclePrediction.fertileStart.format(format)} - ${state.cyclePrediction.fertileEnd.format(format)}"
                            } else {
                                "Not enough data"
                            }
                        }"
                    )
                }
            }
        }

        AnimatedVisibility(visible = showCards, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Period update", style = MaterialTheme.typography.titleLarge)
                    Text("Tap if your period started today. Prediction adjusts immediately.")
                    Button(onClick = onMarkPeriodToday, modifier = Modifier.fillMaxWidth()) {
                        Text("I've had my period today")
                    }
                    OutlinedButton(
                        onClick = onUndoMarkPeriodToday,
                        enabled = state.canUndoPeriodToday,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Undo")
                    }
                }
            }
        }

        AnimatedVisibility(visible = showCards, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Statistics", style = MaterialTheme.typography.headlineSmall)
                    StatRow("Logged cycles", "${state.cycleLogs.size}")
                    StatRow("Average cycle", avgCycleLength?.let { "$it days" } ?: "-")
                    StatRow("Average period", avgPeriodLength?.let { "$it days" } ?: "-")
                    StatRow("Intercourse logs", "${state.intercourseLogs.size}")
                    StatRow("Symptom logs", "${state.symptomLogs.size}")
                    StatRow("Together", togetherDays?.let { "$it days 💕" } ?: "Set anniversary date")
                }
            }
        }

        AnimatedVisibility(visible = showCards, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Mood distribution", style = MaterialTheme.typography.titleLarge)
                    MoodHorizontalBars(moodCounts = moodCounts)
                }
            }
        }

        AnimatedVisibility(visible = showCards, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Flow intensity trend", style = MaterialTheme.typography.titleLarge)
                    RangePicker(selected = flowRange, onSelect = { flowRange = it })
                    LineGraph(
                        values = flowSeries,
                        maxValue = 3f,
                        legend = if (flowRange == 0) "Last 7 days" else "Last 30 days",
                        color = RosePrimary
                    )
                }
            }
        }

        AnimatedVisibility(visible = showCards, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pain meter trend", style = MaterialTheme.typography.titleLarge)
                    RangePicker(selected = painRange, onSelect = { painRange = it })
                    LineGraph(
                        values = painSeries,
                        maxValue = 10f,
                        legend = if (painRange == 0) "Last 7 days" else "Last 30 days",
                        color = RoseAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun RangePicker(selected: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (selected == 0) {
            Button(onClick = { onSelect(0) }) { Text("Week") }
            OutlinedButton(onClick = { onSelect(1) }) { Text("Month") }
        } else {
            OutlinedButton(onClick = { onSelect(0) }) { Text("Week") }
            Button(onClick = { onSelect(1) }) { Text("Month") }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun MoodHorizontalBars(moodCounts: List<Pair<String, Int>>) {
    val max = moodCounts.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        moodCounts.forEach { (mood, count) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(mood, modifier = Modifier.width(90.dp), style = MaterialTheme.typography.bodyMedium)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .background(WhiteRose, RoundedCornerShape(10.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (max == 0) 0f else count.toFloat() / max.toFloat())
                            .height(16.dp)
                            .background(RosePrimary.copy(alpha = 0.82f), RoundedCornerShape(10.dp))
                    )
                }
                Text("$count")
            }
        }
    }
}

@Composable
private fun LineGraph(
    values: List<Float>,
    maxValue: Float,
    legend: String,
    color: Color
) {
    if (values.isEmpty()) {
        Text("Not enough data yet.")
        return
    }
    Text(legend)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(WhiteRose, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        val w = size.width
        val h = size.height
        if (values.size == 1) return@Canvas
        val stepX = w / (values.size - 1)
        var prev: Offset? = null
        values.forEachIndexed { index, value ->
            val x = index * stepX
            val normalized = (value / maxValue).coerceIn(0f, 1f)
            val y = h - (normalized * h)
            val point = Offset(x, y)
            drawCircle(color = color, radius = 5f, center = point)
            prev?.let {
                drawLine(
                    color = color,
                    start = it,
                    end = point,
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
            prev = point
        }
        drawRect(
            color = Color(0x22FFFFFF),
            style = Stroke(width = 1.2f)
        )
    }
}

private fun averageCycleLength(state: ArtemisUiState): Int? {
    val starts = state.cycleLogs
        .mapNotNull { runCatching { LocalDate.parse(it.periodStartIso) }.getOrNull() }
        .sorted()
    if (starts.size < 2) return null
    val deltas = starts.zipWithNext { a, b -> ChronoUnit.DAYS.between(a, b).toInt() }
    return deltas.average().roundToInt()
}

private fun averagePeriodLength(state: ArtemisUiState): Int? {
    if (state.cycleLogs.isEmpty()) return null
    val durations = state.cycleLogs.mapNotNull {
        val start = runCatching { LocalDate.parse(it.periodStartIso) }.getOrNull() ?: return@mapNotNull null
        val end = runCatching { LocalDate.parse(it.periodEndIso) }.getOrNull() ?: return@mapNotNull null
        (ChronoUnit.DAYS.between(start, end) + 1).toInt()
    }
    if (durations.isEmpty()) return null
    return durations.average().roundToInt()
}

private fun moodBreakdown(state: ArtemisUiState): List<Pair<String, Int>> {
    val groups = state.symptomLogs.groupingBy { it.mood }.eachCount()
    if (groups.isEmpty()) return listOf("No data" to 0)
    return groups.entries
        .sortedByDescending { it.value }
        .take(8)
        .map { it.key to it.value }
}

private fun flowSeries(state: ArtemisUiState, days: Int): List<Float> {
    val today = LocalDate.now()
    val map = state.symptomLogs.associateBy { it.dateIso }
    return (days - 1 downTo 0).map { diff ->
        val d = today.minusDays(diff.toLong()).toString()
        val flow = map[d]?.flowIntensity ?: return@map 0f
        when {
            flow.startsWith("Low") -> 1f
            flow.startsWith("Medium") -> 2f
            flow.startsWith("High") -> 3f
            else -> 0f
        }
    }
}

private fun painSeries(state: ArtemisUiState, days: Int): List<Float> {
    val today = LocalDate.now()
    val map = state.symptomLogs.associateBy { it.dateIso }
    return (days - 1 downTo 0).map { diff ->
        val d = today.minusDays(diff.toLong()).toString()
        (map[d]?.painLevel ?: 0).toFloat()
    }
}
