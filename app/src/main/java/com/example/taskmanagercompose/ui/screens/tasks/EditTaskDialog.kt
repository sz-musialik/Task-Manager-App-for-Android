package com.example.taskmanagercompose.ui.screens.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.domain.model.TaskStatus
import com.example.taskmanagercompose.ui.screens.settings.UserSettings
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun EditTaskDialog(
    task: TaskEntity,
    onDismiss: () -> Unit,
    onConfirm: (TaskEntity) -> Unit,
    onDelete: (TaskEntity) -> Unit,
    onPlanTaskClick: (TaskEntity) -> Unit,
    userSettings: UserSettings
) {
    var taskTitle by remember { mutableStateOf(task.title) }
    var selectedStatus by remember { mutableStateOf(task.status) }
    var selectedEmoji by remember { mutableStateOf(task.emoji) }
    var selectedColorHex by remember { mutableStateOf(task.colorHex) }
    var selectedDate by remember { mutableStateOf(task.plannedDate) }
    var selectedStartTime by remember { mutableStateOf(task.startTime) }
    var selectedEndTime by remember { mutableStateOf(task.endTime) }

    var showStatusPicker by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    val emojis = userSettings.customEmojis
    val colors = userSettings.customColors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Edytuj zadanie")
        },

        text = {
            Column {
                // Task name
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = {taskTitle = it},
                    label = {Text("Nazwa zadania")},
                    modifier = Modifier
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.padding(4.dp))

                // Task status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ustaw status",
                        modifier = Modifier
                            .weight(1f)
                    )

                    OutlinedButton (
                        onClick = { showStatusPicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(2f)
                    ) {
                        Text(
                            text = getStatusDisplayName(selectedStatus),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.padding(16.dp))

                Button(
                    onClick = {
                        onPlanTaskClick(task)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Zaplanuj zadanie")
                }

                Spacer(modifier = Modifier.padding(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Data: ")
                    Text(formatMillisToDate(selectedDate))
                }


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Godzina rozpoczęcia: ")
                    Text(formatMillisToTime(selectedStartTime))
                }


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Godzina zakończenia: ")
                    Text(formatMillisToTime(selectedEndTime))
                }


                Spacer(modifier = Modifier.padding(16.dp))

                // Emojis
                Row( modifier = Modifier.fillMaxWidth(), ) {
                    emojis.forEachIndexed { _, emoji ->
                        val isSelected = (selectedEmoji == emoji)

                        Box (
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp)
                                .then(
                                    if (isSelected) Modifier.border(2.dp, Color.White,
                                        RoundedCornerShape(8.dp)).background(Color.White,
                                        RoundedCornerShape(8.dp))
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                modifier = Modifier
                                    .clickable { selectedEmoji = emoji }
                            ) { }
                            Text(
                                text = emoji,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .padding(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.padding(4.dp))

                // Colors
                Row( modifier = Modifier.fillMaxWidth(), ) {
                    colors.forEachIndexed { _, colorHex ->
                        val isSelected = (selectedColorHex == colorHex)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(color = Color(android.graphics.Color.parseColor(colorHex)),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedColorHex = colorHex }
                                    .then(
                                        if (isSelected) Modifier.border(2.dp, Color.White,
                                        RoundedCornerShape(8.dp))
                                        else Modifier
                                    )
                            )
                        }

                    }
                }

                Spacer(modifier = Modifier.padding(16.dp))

                // TODO: Add a confirmation for Removing a Task
                OutlinedButton(
                    onClick = {
                        // onDelete( task )
                        showDeleteConfirmation = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Usuń zadanie",
                        color = Color.Red
                    )
                }
            }
        },


        confirmButton = {
            TextButton(
                onClick = {
                    var editedTask = task.copy(
                        title = taskTitle,
                        status = selectedStatus,
                        emoji = selectedEmoji,
                        colorHex = selectedColorHex,
                        plannedDate = selectedDate,
                        startTime = selectedStartTime,
                        endTime = selectedEndTime
                    )

                    if (taskTitle.isNotBlank()) {
                        onConfirm( editedTask )
                    }
                }
            ) {
                Text("Zapisz")
            }
        },

        dismissButton = {
            TextButton( onClick = {onDismiss()} ) {
                Text("Anuluj")
            }
        }
    )
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = {
                Text(text = "Potwierdź usunięcie")
            },
            text = {
                Text(text = "Czy na pewno chcesz usunąć zadanie ${taskTitle}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete(task)
                    }
                ) {
                    Text(
                        text = "Usuń",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text("Anuluj")
                }
            }
        )
    }

    if (showStatusPicker) {
        AlertDialog(
            title = {Text(text = "Wybierz status zadania")},
            onDismissRequest = { showStatusPicker = false },
            text = {
                Column {
                    TaskStatus.entries.forEachIndexed { index, status ->
                        // User cannot set task status to EXPIRED
                        if (index == 2)
                            return@forEachIndexed

                        TextButton(
                            onClick = {
                                selectedStatus = status

                                // Clearing set dates and times when status changes to UNPLANNED
                                if (selectedStatus == TaskStatus.UNPLANNED) {
                                    selectedDate = null
                                    selectedEndTime = null
                                    selectedStartTime = null
                                }

                                showStatusPicker = false
                            }
                        ) {
                            Text(text = getStatusDisplayName(status))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    }
}

private fun getStatusDisplayName(status: TaskStatus): String {
    return when (status) {
        TaskStatus.PLANNED -> "Zaplanowane"
        TaskStatus.UNPLANNED -> "Niezaplanowane"
        TaskStatus.COMPLETED -> "Ukończone"
        TaskStatus.EXPIRED -> "Wygasłe"
    }
}

private fun formatMillisToDate(millis: Long?): String {
    if (millis == null)
        return "-"

    val localDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.getDefault())
    return localDate.format(formatter)
}

private fun formatMillisToTime(millis: Long?): String {
    if (millis == null)
        return "-"

    val localTime = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalTime()
    val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    return localTime.format(formatter)
}
