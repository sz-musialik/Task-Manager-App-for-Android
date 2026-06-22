package com.example.taskmanagercompose.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanagercompose.data.local.TaskDao
import com.example.taskmanagercompose.data.local.TaskDatabase
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.domain.model.TaskStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TasksViewModel(private val taskDao: TaskDao) : ViewModel() {
    val allTasks: StateFlow<List<TaskEntity>> = taskDao.selectAll().map { tasks ->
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
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // To call use: viewModel.plannedTasks.collectAsStateWithLifecycle()
    val plannedTasks: StateFlow<List<TaskEntity>> = allTasks.map { list -> list.filter { it.status == TaskStatus.PLANNED } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val unplannedTasks: StateFlow<List<TaskEntity>> = allTasks.map { list -> list.filter { it.status == TaskStatus.UNPLANNED } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val completedTasks: StateFlow<List<TaskEntity>> = allTasks.map { list -> list.filter { it.status == TaskStatus.COMPLETED } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val expiredTasks: StateFlow<List<TaskEntity>> = allTasks.map { list -> list.filter { it.status == TaskStatus.EXPIRED } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.insert(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.delete(task)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.update(task)
        }
    }
}