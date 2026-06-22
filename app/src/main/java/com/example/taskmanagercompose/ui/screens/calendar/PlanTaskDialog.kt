package com.example.taskmanagercompose.ui.screens.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanTaskDialog(
    taskTitle: String,
    date: LocalDate,
    initialHour: Int,
    onDismiss: () -> Unit,
    onConfirm: (startTime: LocalTime, endTime: LocalTime) -> Unit
) {
    var startTime by remember { mutableStateOf(LocalTime.of(initialHour, 0)) }
    var endTime by remember { mutableStateOf(LocalTime.of(initialHour, 0).plusHours(1)) }

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault())

    val isTimeValid = endTime.isAfter(startTime)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Planowanie zadania",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Zadanie: ", color = Color.Gray, fontSize = 14.sp)
                Text(text = taskTitle, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "Przedział czasowy:", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Start hour
                    OutlinedButton(
                        onClick = { showStartTimePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Od", fontSize = 12.sp, color = Color.Gray)
                            Text(startTime.format(timeFormatter), fontSize = 16.sp, color = Color.Black)
                        }
                    }

                    Text(
                        text = "-",
                        color = Color.Gray,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                    )

                    // End hour
                    OutlinedButton(
                        onClick = { showEndTimePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Do", fontSize = 12.sp, color = Color.Gray)
                            Text(endTime.format(timeFormatter), fontSize = 16.sp, color = Color.Black)
                        }
                    }
                }

                if (!isTimeValid) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Błąd! Czas zakończenia musi być późniejszy niż czas rozpoczęcia.",
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(startTime, endTime) },
                enabled = isTimeValid
            ) {
                Text("Potwierdź")
            }
        },
        dismissButton = {
            TextButton( onClick = onDismiss ) {
                Text("Anuluj")
            }
        }
    )

    // Start Time Picker
    if (showStartTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = startTime.hour,
            initialMinute = startTime.minute,
            is24Hour = true
        )

        Dialog(onDismissRequest = { showStartTimePicker = false }) {
            Card(modifier = Modifier.padding(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Wybierz godzinę rozpoczęcia", modifier = Modifier.padding(bottom = 16.dp), fontWeight = FontWeight.Bold)
                    TimePicker(state = timePickerState)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                        TextButton(onClick = { showStartTimePicker = false }) { Text("Anuluj") }
                        TextButton(onClick = {
                            startTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                            showStartTimePicker = false
                        }) { Text("OK") }
                    }
                }
            }
        }
    }

    // End Time Picker
    if (showEndTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = endTime.hour,
            initialMinute = endTime.minute,
            is24Hour = true
        )

        Dialog(onDismissRequest = { showEndTimePicker = false }) {
            Card(modifier = Modifier.padding(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Wybierz godzinę zakończenia", modifier = Modifier.padding(bottom = 16.dp), fontWeight = FontWeight.Bold)
                    TimePicker(state = timePickerState)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                        TextButton(onClick = { showEndTimePicker = false }) { Text("Anuluj") }
                        TextButton(onClick = {
                            endTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                            showEndTimePicker = false
                        }) { Text("OK") }
                    }
                }
            }
        }
    }
}