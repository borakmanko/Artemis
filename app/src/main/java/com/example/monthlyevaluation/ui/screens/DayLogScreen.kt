package com.example.monthlyevaluation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.monthlyevaluation.data.local.entity.IntercourseLogEntity
import com.example.monthlyevaluation.data.local.entity.SymptomLogEntity
import java.time.LocalDate

private val moodOptions = listOf(
    "Happy 😊", "Calm 😌", "Romantic 💕", "Energetic ⚡", "Neutral 😐",
    "Anxious 😟", "Sad 😢", "Angry 😠", "Irritable 😤", "Tired 😴"
)

private val flowOptions = listOf("Low 🌿", "Medium 🌸", "High 🔴")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayLogScreen(
    selectedDate: LocalDate,
    intercourseLogs: List<IntercourseLogEntity>,
    symptomLogs: List<SymptomLogEntity>,
    onSaveIntercourse: (String, Boolean) -> Unit,
    onSaveSymptoms: (String, Boolean, String, Boolean, String, String, Int) -> Unit
) {
    val existingIntercourse = intercourseLogs.find { it.dateIso == selectedDate.toString() }
    val existingSymptoms = symptomLogs.find { it.dateIso == selectedDate.toString() }

    var isIntercourseLogged by remember(selectedDate, existingIntercourse) { mutableStateOf(existingIntercourse != null) }
    var isProtected by remember(selectedDate, existingIntercourse) { mutableStateOf(existingIntercourse?.isProtected ?: true) }
    var cramps by remember(selectedDate, existingSymptoms) { mutableStateOf(existingSymptoms?.cramps ?: false) }
    var headache by remember(selectedDate, existingSymptoms) { mutableStateOf(existingSymptoms?.headache ?: false) }
    var mood by remember(selectedDate, existingSymptoms) { mutableStateOf(existingSymptoms?.mood ?: moodOptions.first()) }
    var flow by remember(selectedDate, existingSymptoms) { mutableStateOf(existingSymptoms?.flowIntensity ?: flowOptions.first()) }
    var foodCraving by remember(selectedDate, existingSymptoms) { mutableStateOf(existingSymptoms?.foodCraving ?: "") }
    var painLevel by remember(selectedDate, existingSymptoms) { mutableFloatStateOf((existingSymptoms?.painLevel ?: 0).toFloat()) }
    var showContent by remember { mutableStateOf(false) }
    var moodExpanded by remember { mutableStateOf(false) }
    var flowExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { showContent = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Edit day logs for $selectedDate", style = MaterialTheme.typography.titleLarge)
        Text("Long-press a date in Calendar to edit.")

        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isIntercourseLogged, onCheckedChange = { isIntercourseLogged = it })
                        Text("Log intercourse")
                    }
                    if (isIntercourseLogged) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = isProtected, onClick = { isProtected = true })
                            Text("Protected")
                            Spacer(modifier = Modifier.width(8.dp))
                            RadioButton(selected = !isProtected, onClick = { isProtected = false })
                            Text("Unprotected")
                        }
                    }
                    Button(
                        onClick = { if (isIntercourseLogged) onSaveIntercourse(selectedDate.toString(), isProtected) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save intercourse log")
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = cramps, onCheckedChange = { cramps = it })
                        Text("Cramps")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = headache, onCheckedChange = { headache = it })
                        Text("Headache")
                    }

                    ExposedDropdownMenuBox(expanded = moodExpanded, onExpandedChange = { moodExpanded = !moodExpanded }) {
                        OutlinedTextField(
                            value = mood,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mood") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = moodExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = moodExpanded, onDismissRequest = { moodExpanded = false }) {
                            moodOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        mood = option
                                        moodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(expanded = flowExpanded, onExpandedChange = { flowExpanded = !flowExpanded }) {
                        OutlinedTextField(
                            value = flow,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Flow intensity") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = flowExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = flowExpanded, onDismissRequest = { flowExpanded = false }) {
                            flowOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        flow = option
                                        flowExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text("Pain meter: ${painLevel.toInt()}/10")
                    Slider(
                        value = painLevel,
                        onValueChange = { painLevel = it },
                        valueRange = 0f..10f,
                        steps = 9
                    )

                    OutlinedTextField(
                        value = foodCraving,
                        onValueChange = { foodCraving = it },
                        label = { Text("Food craving") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSaveSymptoms(
                                selectedDate.toString(),
                                cramps,
                                mood,
                                headache,
                                flow,
                                foodCraving,
                                painLevel.toInt()
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save symptom log")
                    }
                }
            }
        }
    }
}
