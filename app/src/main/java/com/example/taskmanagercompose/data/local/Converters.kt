package com.example.taskmanagercompose.data.local

import androidx.room.TypeConverter
import com.example.taskmanagercompose.domain.model.TaskStatus

class Converters {
    @TypeConverter
    public fun taskStatusToString(status: TaskStatus): String  {
        val statusString = status.name

        return statusString
    }

    @TypeConverter
    public fun stringToTaskStatus(taskString: String): TaskStatus {
        val taskStatus = enumValueOf<TaskStatus>(taskString)

        return taskStatus
    }
}