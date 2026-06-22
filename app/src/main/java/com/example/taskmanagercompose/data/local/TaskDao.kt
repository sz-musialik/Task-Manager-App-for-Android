package com.example.taskmanagercompose.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

@Dao
interface TaskDao {
    // Select all tasks
    @Query("SELECT * FROM tasks_list;")
    fun selectAll(): Flow<List<TaskEntity>>

    // Select completed tasks
    @Query("SELECT * FROM tasks_list WHERE status='COMPLETED';")
    fun selectCompleted(): Flow<List<TaskEntity>>

    // Select tasks for Month
    @Query("SELECT * FROM tasks_list WHERE plannedDate BETWEEN :startMillis AND :endMillis;")
    fun selectTasksForMonth(startMillis: Long, endMillis: Long): Flow<List<TaskEntity>>

    // TODO: Change function parameters
    // Select tasks for Day
    @Query("SELECT * FROM tasks_list WHERE plannedDate = :date;")
    fun selectTasksForDay(date: String): Flow<List<TaskEntity>>

    // Select tasks planned for today
    @Query("SELECT * FROM tasks_list WHERE plannedDate BETWEEN :startDayTime AND :endDayTime;")
    fun selectPlannedForToday(startDayTime: Long, endDayTime: Long): Flow<List<TaskEntity>>

    @Insert
    suspend fun insert(item: TaskEntity)

    @Update
    suspend fun update(item: TaskEntity)

    @Delete
    suspend fun delete(item: TaskEntity)
}