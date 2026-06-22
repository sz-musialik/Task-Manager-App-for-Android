package com.example.taskmanagercompose.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.taskmanagercompose.domain.model.TaskStatus

@Entity(tableName = "tasks_list")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val title: String,
    val status: TaskStatus, // PLANNED, UNPLANNED, EXPIRED, COMPLETED
    val startTime: Long?,   // Godzina
    val endTime: Long?,     // Godzina
    val plannedDate: Long?, // Data
    val emoji: String,
    val colorHex: String
)