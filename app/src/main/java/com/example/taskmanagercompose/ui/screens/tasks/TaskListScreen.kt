package com.example.taskmanagercompose.ui.screens.tasks

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.domain.model.TaskStatus
import com.example.taskmanagercompose.ui.screens.calendar.CalendarViewModel
import com.example.taskmanagercompose.ui.screens.settings.UserSettings
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskListScreen(
    viewModel: TasksViewModel,
    modifier: Modifier = Modifier,
    onNavigateToCalendar: () -> Unit,
    calendarViewModel: CalendarViewModel,
    initialTabIndex: Int,
    userSettings: UserSettings
) {
    val plannedTasks = viewModel.plannedTasks.collectAsStateWithLifecycle()
    val unplannedTasks = viewModel.unplannedTasks.collectAsStateWithLifecycle()
    val completedTasks = viewModel.completedTasks.collectAsStateWithLifecycle()
    val expiredTasks = viewModel.expiredTasks.collectAsStateWithLifecycle()
    val tabs = listOf("Zaplanowane", "Niezaplanowane", "Ukończone", "Zaległe")

    var selectedTabIndex by remember { mutableIntStateOf(initialTabIndex) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    Column(
        modifier = modifier
    ) {
        TabRow(selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = ( selectedTabIndex == index ),
                    onClick = { selectedTabIndex = index },
                    content = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 4.dp)
                        )
                    }
                )
            }
        }

        val currentTasks = when (selectedTabIndex) {
            0 -> plannedTasks.value
            1 -> unplannedTasks.value
            2 -> completedTasks.value
            3 -> expiredTasks.value
            else -> error("The tab index is incorrect.")
        }

        LazyColumn {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { showAddDialog = true }
                ) {

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Zaznacz zadanie",
                            modifier = Modifier
                                .size(24.dp)
                        )
                    }
                }
            }

            items(currentTasks) {task ->
                val isTaskCompleted = task.status == TaskStatus.COMPLETED

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(android.graphics.Color.parseColor(task.colorHex))
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clickable { editingTask = task }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Emoji
                        Text(
                            text = task.emoji,
                            fontSize = 24.sp,
                            modifier = Modifier
                                .padding(start = 16.dp, top = 16.dp, bottom = 16.dp)
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            // Title
                            Text(
                                text = task.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = if (isTaskCompleted) {
                                    TextStyle(
                                        textDecoration = TextDecoration.LineThrough,
                                        color = Color.Gray
                                    )
                                } else {
                                    TextStyle(
                                        color = Color.Black
                                    )
                                },
                                modifier = Modifier
                                    .padding(start = 16.dp)
                            )

                            // Date and Time if planned
                            if (task.plannedDate != null && task.status == TaskStatus.PLANNED) {
                                Row(
                                    modifier = Modifier
                                        .padding(top = 8.dp, start = 16.dp)
                                ) {
                                    Text(
                                        text = formatMillisToDate(task.plannedDate),
                                        fontSize = 14.sp,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                    )

                                    Text(
                                        text = formatMillisToTime(task.startTime),
                                        fontSize = 14.sp,
                                    )
                                }
                            }
                        }

                        IconButton(
                            modifier = Modifier.padding(8.dp),
                            onClick = {
                                val newStatus = if (isTaskCompleted) {
                                    if (task.plannedDate != null) TaskStatus.PLANNED else TaskStatus.UNPLANNED
                                } else {
                                    TaskStatus.COMPLETED
                                }
                                viewModel.updateTask(task.copy(status = newStatus))
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Zaznacz zadanie",
                                tint = if (isTaskCompleted) Color(0xFF359D73) else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // Displaying dialog for Adding a Task
        if (showAddDialog) {
            val defaultStatus = when (selectedTabIndex) {
                0 -> TaskStatus.PLANNED
                1 -> TaskStatus.UNPLANNED
                2 -> TaskStatus.COMPLETED
                3 -> TaskStatus.EXPIRED
                else -> error("The tab index is incorrect.")
            }

            AddTaskDialog(
                initialStatus = defaultStatus,
                onDismiss = { showAddDialog = false },
                onConfirm = { title, status, emoji, colorHex ->
                    viewModel.addTask(
                        TaskEntity(
                            title = title,
                            status = status,
                            startTime = null,
                            endTime = null,
                            plannedDate = null,
                            emoji = emoji,
                            colorHex = colorHex
                        )
                    )
                    showAddDialog = false
                },
                userSettings = userSettings
            )
        }

        // Displaying dialog for Editing a Task
        if (editingTask != null) {
            EditTaskDialog(
                task = editingTask!!,
                onDismiss = { editingTask = null },
                onConfirm = { task ->
                    viewModel.updateTask( task )
                    editingTask = null
                },
                onDelete = {
                    task -> viewModel.deleteTask(task)
                    editingTask = null
                },
                onPlanTaskClick = { task ->
                    calendarViewModel.startPlanningTask(task)
                    editingTask = null
                    onNavigateToCalendar()
                },
                userSettings = userSettings
            )
        }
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