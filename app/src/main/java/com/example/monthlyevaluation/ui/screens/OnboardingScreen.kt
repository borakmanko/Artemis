package com.example.monthlyevaluation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onSave: (name: String, birthdayIso: String?, cycleLength: Int, periodLength: Int, anniversaryIso: String?) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var birthday by rememberSaveable { mutableStateOf("") }
    var cycleLength by rememberSaveable { mutableStateOf("28") }
    var periodLength by rememberSaveable { mutableStateOf("5") }
    var anniversary by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Welcome to Artemis 🌸")
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = birthday,
                    onValueChange = { birthday = it },
                    label = { Text("Birthday (YYYY-MM-DD, optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cycleLength,
                    onValueChange = { cycleLength = it.filter(Char::isDigit) },
                    label = { Text("Average cycle length (default 28)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = periodLength,
                    onValueChange = { periodLength = it.filter(Char::isDigit) },
                    label = { Text("Average period length (default 5)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = anniversary,
                    onValueChange = { anniversary = it },
                    label = { Text("Anniversary (YYYY-MM-DD, optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(
                                name.trim(),
                                birthday.takeIf { it.isNotBlank() },
                                cycleLength.toIntOrNull() ?: 28,
                                periodLength.toIntOrNull() ?: 5,
                                anniversary.takeIf { it.isNotBlank() }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create Artemis Profile")
                }
            }
        }
    }
}
