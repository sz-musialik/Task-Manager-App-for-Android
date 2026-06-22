package com.example.taskmanagercompose.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.ui.screens.settings.UserSettings
import com.example.taskmanagercompose.ui.screens.tasks.EditTaskDialog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    modifier: Modifier = Modifier,
    userSettings: UserSettings
) {
    var hourToConfirmPlan by remember { mutableStateOf<Int?>(null) }

    val views = listOf("Miesiąc", "Dzień")
    var selectedViewIndex by remember { mutableIntStateOf(0) }

    val monthTasks by viewModel.tasksInCurrentMonth.collectAsStateWithLifecycle()
    val daysInCurrentMonth = viewModel.generateDaysForMonth(viewModel.currentYearMonth, monthTasks)

    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    Column(modifier = modifier) {
        TabRow(selectedViewIndex) {
            views.forEachIndexed { index, title ->
                Tab(
                    selected = ( selectedViewIndex == index ),
                    onClick = { selectedViewIndex = index },
                    content = {
                        Text(
                            title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 4.dp)
                        )
                    }
                )
            }
        }

        when (selectedViewIndex) {
            0 -> {
                // TODO: Instead of "Czerwca 2026" it's supposed to return "Czerwiec 2026"
                val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("pl"))
                val monthLabel = viewModel.currentYearMonth.format(formatter).replaceFirstChar { it.uppercase() }

                // Month Navigation Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            viewModel.moveToPreviousMonth()
                        }
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Icon") }

                    Text(monthLabel)

                    IconButton(
                        onClick = {
                            viewModel.moveToNextMonth()
                        }
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Icon") }
                }

                val daysOfWeek = listOf("Pn", "Wt", "Śr", "Czw", "Pt", "Sob", "Nd")

                // Days of Week
                LazyVerticalGrid (
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    items(daysOfWeek) { dayName ->
                        Text(
                            text = dayName,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                        )
                    }
                }

                // Month Days Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    items(daysInCurrentMonth) { day ->
                        if (day.date == null) {
                            Box( modifier = Modifier.padding(4.dp) )
                        } else {
                            val textColor = if (day.isToday) Color.Red else Color.Black;

                            Card(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clickable {
                                        viewModel.selectDate(day.date)

                                        // Swap to Timeline View
                                        selectedViewIndex = 1
                                    },
                            ) {
                                Column() {
                                    // Date number
                                    Text(
                                        day.date.dayOfMonth.toString(),
                                        color = textColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .height(8.dp)
                                            .fillMaxWidth()
                                    ) {
                                        if (day.tasksCount in 1..3) {
                                            repeat(day.tasksCount) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(horizontal = 1.dp)
                                                        .size(5.dp)
                                                        .background(Color.Gray, shape = CircleShape)
                                                )
                                            }
                                        } else if (day.tasksCount > 3) {
                                            repeat(3) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(horizontal = 1.dp)
                                                        .size(5.dp)
                                                        .background(Color.Gray, shape = CircleShape)
                                                )
                                            }

                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = "Icon",
                                                modifier = Modifier.requiredSize(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                val dayTasks by viewModel.tasksInSelectedDay.collectAsStateWithLifecycle()

                Column(modifier = Modifier.fillMaxWidth()) {
                    val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("pl"))

                    // Header
                    Text(
                        text = "Zadania na dzień: ${viewModel.selectedDate.format(formatter)}",
                        modifier = Modifier.padding(16.dp),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    // Timeline body
                    DayTimeline(
                        tasks = dayTasks,
                        onTaskClick = { task ->
                            editingTask = task
                        },
                        onHourClick = { hour ->
                            if (viewModel.taskToPlan != null) {
                                hourToConfirmPlan = hour
                            }
                        },
                        modifier = Modifier.weight(1f),
                        isToday = (viewModel.selectedDate == LocalDate.now()),
                        onTaskStatusToggle = { task ->
                            val isTaskCompleted = task.status == com.example.taskmanagercompose.domain.model.TaskStatus.COMPLETED

                            val newStatus = if (isTaskCompleted) {
                                if (task.plannedDate != null) com.example.taskmanagercompose.domain.model.TaskStatus.PLANNED
                                else com.example.taskmanagercompose.domain.model.TaskStatus.UNPLANNED
                            } else {
                                com.example.taskmanagercompose.domain.model.TaskStatus.COMPLETED
                            }

                            viewModel.updateTask(task.copy(status = newStatus))
                        }
                    )

                    // Confirming planning hour Dialog
                    hourToConfirmPlan?.let { hour ->
                        viewModel.taskToPlan?.let { task ->
                            PlanTaskDialog(
                                taskTitle = task.title,
                                date = viewModel.selectedDate,
                                initialHour = hour,
                                onDismiss = { hourToConfirmPlan = null },
                                onConfirm = { selectedStart, selectedEnd ->
                                    viewModel.planTaskAt(viewModel.selectedDate, selectedStart, selectedEnd)
                                    hourToConfirmPlan = null

                                    // Return to Month View
                                    selectedViewIndex = 0
                                }
                            )
                        }
                    }
                }

                if (editingTask != null) {
                    EditTaskDialog(
                        task = editingTask!!,
                        onDismiss = { editingTask = null },
                        onConfirm = { updatedTask ->
                            viewModel.updateTask(updatedTask)
                            editingTask = null
                        },
                        onDelete = { taskToDelete ->
                            viewModel.deleteTask(taskToDelete)
                            editingTask = null
                        },
                        onPlanTaskClick = { taskToReplan ->
                            viewModel.startPlanningTask(taskToReplan)
                            editingTask = null
                            selectedViewIndex = 0
                        },
                        userSettings = userSettings
                    )
                }
            }
        }
    }
}