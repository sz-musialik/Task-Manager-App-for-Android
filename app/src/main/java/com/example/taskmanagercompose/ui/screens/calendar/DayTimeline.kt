package com.example.taskmanagercompose.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.domain.model.TaskStatus
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun DayTimeline(
    tasks: List<TaskEntity>,
    onTaskClick: (TaskEntity) -> Unit,
    onHourClick: (Int) -> Unit,
    onTaskStatusToggle: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier,
    isToday: Boolean = true
) {
    val hourHeightDp = 80.dp
    val quarterHeightDp = hourHeightDp / 4
    var currentTime by remember { mutableStateOf(LocalTime.now()) }

    LaunchedEffect(key1 = isToday) {
        if (isToday) {
            while (true) {
                currentTime = LocalTime.now()

                // Update every 60 seconds
                delay(60000)
            }
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(24 * 4) { index ->
                val hour = index / 4
                val minute = (index % 4) * 15

                val slotStart = LocalTime.of(hour, minute)
                val slotEnd = slotStart.plusMinutes(15)

                val isFullHour = (minute == 0)
                val hourLabel = String.format(java.util.Locale.getDefault(), "%02d:00", hour)

                val tasksInThisQuarter = tasks.filter { task ->
                    if (task.startTime == null || task.endTime == null) return@filter false

                    val taskStart = Instant.ofEpochMilli(task.startTime).atZone(ZoneOffset.UTC).toLocalTime()
                    val taskEnd = Instant.ofEpochMilli(task.endTime).atZone(ZoneOffset.UTC).toLocalTime()

                    taskStart < slotEnd && taskEnd > slotStart
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(quarterHeightDp)
                ) {
                    // Hour labels
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier
                            .width(60.dp)
                            .fillMaxHeight()
                            //.padding(top = 8.dp)
                    ) {
                        if (isFullHour) {
                            Text(
                                hourLabel,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier
                                    .offset(y = (-2).dp)
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(Color.LightGray)
                    )

                    // Task visualization
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onHourClick(hour) }
                    ) {
                        if (tasksInThisQuarter.isEmpty()) {
                            Box(modifier = Modifier.weight(1f))
                        } else {
                            tasksInThisQuarter.forEach { task ->
                                val taskStart = Instant.ofEpochMilli(task.startTime!!).atZone(ZoneOffset.UTC).toLocalTime()
                                val taskEnd = Instant.ofEpochMilli(task.endTime!!).atZone(ZoneOffset.UTC).toLocalTime()

                                val isFirstQuarter = (slotStart <= taskStart && taskStart < slotEnd)
                                val isLastQuarter = (slotStart < taskEnd && taskEnd <= slotEnd)

                                val isTaskCompleted = task.status == TaskStatus.COMPLETED

                                val shape = when {
                                    isFirstQuarter && isLastQuarter -> RoundedCornerShape(8.dp)
                                    isFirstQuarter -> RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                    isLastQuarter -> RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                                    else -> RoundedCornerShape(0.dp)
                                }

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(android.graphics.Color.parseColor(task.colorHex)).copy(alpha = if (isTaskCompleted) 0.5f else 1f)
                                    ),
                                    shape = shape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight()
                                        .padding(
                                            start = 8.dp,
                                            end = 8.dp,
                                            top = if (isFirstQuarter) 2.dp else 0.dp,
                                            bottom = if (isLastQuarter) 2.dp else 0.dp
                                        )
                                        .clickable { onTaskClick(task) }
                                ) {
                                    if (isFirstQuarter) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .padding(horizontal = 12.dp)
                                                .fillMaxHeight()
                                        ) {
                                            Text(
                                                text = task.emoji,
                                                modifier = Modifier.padding(end = 8.dp)
                                            )
                                            Text(
                                                text = task.title,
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
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )

                                            IconButton(
                                                onClick = { onTaskStatusToggle(task) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isTaskCompleted) Icons.Default.CheckCircle else Icons.Default.AddCircle,
                                                    contentDescription = "Zaznacz zadanie",
                                                    tint = if (isTaskCompleted) Color(0xFF359D73) else Color.Gray,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isToday && currentTime >= slotStart && currentTime < slotEnd) {
                        // Obliczamy ile minut upłynęło od początku tego kwadransa (0 do 14)
                        val minutesIntoQuarter = currentTime.minute % 15
                        val indicatorYOffset = (minutesIntoQuarter / 15.0) * quarterHeightDp.value

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = indicatorYOffset.dp)
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Current time Display
                            Box(
                                modifier = Modifier
                                    .offset(x = (-62).dp)
                                    .width(60.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                                    color = Color.Red,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .background(Color.LightGray)
                                        .padding(horizontal = 4.dp)
                                )
                            }

                            // Current time indicator
                            HorizontalDivider(
                                color = Color.Red,
                                thickness = 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .offset(x = (-60).dp)
                            )

                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .offset(x = (-60).dp)
                                    .background(Color.Red, shape = CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}