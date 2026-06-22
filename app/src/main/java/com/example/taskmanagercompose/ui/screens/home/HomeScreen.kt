package com.example.taskmanagercompose.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskmanagercompose.ui.screens.calendar.DayTimeline

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToExpiredTasks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expiredCount by viewModel.expiredTasksCount.collectAsStateWithLifecycle()
    val tasksToday by viewModel.tasksToday.collectAsStateWithLifecycle()

    println("Masz " + expiredCount + " zaległych zadań.")
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Dzień dobry ${viewModel.username}!",
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (expiredCount > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onNavigateToExpiredTasks() }
                ) {
                    Text(
                        text = "Masz $expiredCount zadań do przeglądu",
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Icon",
                        Modifier.size(20.dp)
                    )
                }
            }

            var taskAmountText = "Nie masz zaplanowanych na dziś żadnych zadań"

            if (tasksToday.size == 1) {
                taskAmountText = "Masz dziś 1 zaplanowane zadanie"
            } else if (tasksToday.size < 5) {
                taskAmountText = "Masz dziś ${tasksToday.size} zaplanowane zadania"
            } else if (tasksToday.size > 5) {
                taskAmountText = "Masz dziś ${tasksToday.size} zaplanowanych zadań"
            }

            Text(
                text = taskAmountText,
                fontSize = 12.sp,
                modifier = Modifier
                    .padding(vertical = 4.dp)
            )
        }
        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

        DayTimeline(
            tasks = tasksToday,
            onTaskClick = {},
            onHourClick = {},
            modifier = Modifier.weight(1f),
            isToday = true,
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
    }
}