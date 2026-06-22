package com.example.taskmanagercompose.ui.screens.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmanagercompose.domain.model.TaskStatus
import com.example.taskmanagercompose.ui.screens.settings.UserSettings

@Composable
fun AddTaskDialog(
    initialStatus: TaskStatus,
    onDismiss: () -> Unit,
    onConfirm: (title: String, status: TaskStatus, emoji: String, colorHex: String) -> Unit,
    userSettings: UserSettings
) {
    var taskTitle by remember { mutableStateOf("") }
    // var selectedStatus by remember { mutableStateOf(initialStatus) }
    val selectedStatus = TaskStatus.UNPLANNED
    var selectedEmoji by remember { mutableStateOf(userSettings.customEmojis.first()) }
    var selectedColorHex by remember { mutableStateOf(userSettings.customColors.first()) }

    val emojis = userSettings.customEmojis
    val colors = userSettings.customColors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Dodaj nowe zadanie")
        },

        text = {
            Column {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = {taskTitle = it},
                    label = {Text("Nazwa zadania")},
                    modifier = Modifier
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.padding(4.dp))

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
            }
        },

        confirmButton = {
            TextButton( onClick = {
                if (taskTitle.isNotBlank()) {
                    onConfirm(
                        taskTitle,
                        selectedStatus,
                        selectedEmoji,
                        selectedColorHex
                    )
                }
            } ) {
                Text("Zapisz")
            }
        },

        dismissButton = {
            TextButton( onClick = {onDismiss()} ) {
                Text("Anuluj")
            }
        }
    )
}