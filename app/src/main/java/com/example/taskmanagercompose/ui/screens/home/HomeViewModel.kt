package com.example.taskmanagercompose.ui.screens.home

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanagercompose.data.local.TaskDao
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.domain.model.TaskStatus
import com.example.taskmanagercompose.ui.screens.settings.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class HomeViewModel(
    private val taskDao: TaskDao,
    private val userSettings: UserSettings
) : ViewModel() {
    val username: String
        get() = userSettings.username

    private val allTasksFlow = taskDao.selectAll().map { tasks ->
        val currentTimeMillis = System.currentTimeMillis()
        val tasksToUpdateInDb = mutableListOf<TaskEntity>()

        // Updating expired tasks Status
        val processedTasks = tasks.map { task ->
            if (task.status == TaskStatus.PLANNED && task.endTime != null && currentTimeMillis > task.endTime) {
                val expiredTask = task.copy(status = TaskStatus.EXPIRED)
                tasksToUpdateInDb.add(expiredTask)

                expiredTask
            } else {
                task
            }
        }

        if (tasksToUpdateInDb.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO) {
                tasksToUpdateInDb.forEach { taskDao.update(it) }
            }
        }

        processedTasks
    }

    val expiredTasksCount: StateFlow<Int> = allTasksFlow
        .map { tasks -> tasks.count() { it.status == TaskStatus.EXPIRED } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val tasksToday: StateFlow<List<TaskEntity>> = allTasksFlow
        .map { tasks ->
            val today = LocalDate.now()
            tasks.filter { task ->
                task.status == TaskStatus.PLANNED && task.plannedDate?.let { timestamp ->
                    Instant.ofEpochMilli(timestamp)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate() == today
                } ?: false
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    fun updateTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.update(task)
        }
    }
}