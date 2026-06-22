package com.example.taskmanagercompose.ui.screens.calendar

import android.icu.util.TimeZone
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanagercompose.data.local.TaskDao
import com.example.taskmanagercompose.data.local.TaskDatabase
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.domain.model.TaskStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.flatMap
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.Year
import java.time.YearMonth
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(private val taskDao: TaskDao) : ViewModel() {
    var taskToPlan by mutableStateOf<TaskEntity?>(null)
        private set

    var currentYearMonth by mutableStateOf(YearMonth.now())
    var selectedDate by mutableStateOf<LocalDate>(LocalDate.now())
        private set
    private val snapshotMonthFlow = snapshotFlow { currentYearMonth }
    private val snapshotDayFlow = snapshotFlow { selectedDate }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.update(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.delete(task)
        }
    }

    val tasksInCurrentMonth: StateFlow<List<TaskEntity>> = snapshotMonthFlow
        .flatMapLatest { yearMonth ->
            val startOfMonth = yearMonth.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59).toInstant(ZoneOffset.UTC).toEpochMilli()

            taskDao.selectTasksForMonth(startMillis = startOfMonth, endMillis = endOfMonth)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val tasksInSelectedDay: StateFlow<List<TaskEntity>> = snapshotDayFlow
        .flatMapLatest { date ->
            val startOfDay = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val endOfDay = date.atTime(23, 59, 59).toInstant(ZoneOffset.UTC).toEpochMilli()

            // TODO: Refactor method name
            taskDao.selectTasksForMonth(startOfDay, endOfDay)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun moveToNextMonth() {
        currentYearMonth = currentYearMonth.plusMonths(1)
    }

    fun moveToPreviousMonth() {
        currentYearMonth = currentYearMonth.minusMonths(1)
    }

    fun generateDaysForMonth( targetMonth: YearMonth, tasks: List<TaskEntity> ): List<CalendarDay> {
        // First day of week of month
        val firstDayOfMonth = targetMonth.atDay(1).dayOfWeek
        val emptyDaysBefore: Int = firstDayOfMonth.value - 1
        val daysInMonth = targetMonth.lengthOfMonth()
        val daysList = mutableListOf<CalendarDay>()

        // Adding empty days in front
        for (i in 1..emptyDaysBefore) {
            daysList.add(
                CalendarDay(
                    date = null,
                    isCurrentMonth = false,
                    isToday = false,
                    tasksCount = 0
                )
            )
        }

        // Adding nonempty days
        for (i in 1..daysInMonth) {
            val date = targetMonth.atDay(i)
            val isCurrentMonth = true
            val isToday = (date == LocalDate.now())

            // Counting Tasks for current day (Sending and Filtering 1 Query instead of Sending 31)
            val tasksCount = tasks.count { task ->
                val matchesDate = task.plannedDate?.let { timestamp ->
                    Instant.ofEpochMilli(timestamp).atZone(ZoneOffset.UTC).toLocalDate() == date
                } ?: false

                // Unfiltering Completed and ExpiredTasks
                matchesDate && task.status == TaskStatus.PLANNED
            }

            daysList.add(
                CalendarDay(
                    date = date,
                    isCurrentMonth = isCurrentMonth,
                    isToday = isToday,
                    tasksCount = tasksCount
                )
            )
        }

        return daysList
    }

    fun selectDate(date: LocalDate) {
        selectedDate = date
    }

    fun startPlanningTask(task: TaskEntity) {
        taskToPlan = task
    }

    fun clearPlanningStage() {
        taskToPlan = null
    }

    fun planTaskAt(date: LocalDate, startTime: LocalTime, endTime: LocalTime) {
        val currentTask = taskToPlan ?: return

        val plannedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val startTimeMillis = date.atTime(startTime).toInstant(ZoneOffset.UTC).toEpochMilli()
        val endTimeMillis = date.atTime(endTime).toInstant(ZoneOffset.UTC).toEpochMilli()

        val updatedTask = currentTask.copy(
            status = TaskStatus.PLANNED,
            plannedDate = plannedDateMillis,
            startTime = startTimeMillis,
            endTime = endTimeMillis
        )

        viewModelScope.launch(Dispatchers.IO) {
            taskDao.update(updatedTask)
        }

        clearPlanningStage()
    }
}