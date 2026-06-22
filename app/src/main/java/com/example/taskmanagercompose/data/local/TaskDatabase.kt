package com.example.taskmanagercompose.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@TypeConverters(Converters::class)
@Database(entities = [TaskEntity::class], version = 1)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao() : TaskDao

    // Singleton - Only one instance of the database
    companion object {
        private var INSTANCE: TaskDatabase? = null

        fun getInstance(context: Context) : TaskDatabase {
            synchronized(this) {
                var instance = INSTANCE

                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        TaskDatabase::class.java,
                        "task_list_database"
                    ).fallbackToDestructiveMigration(true).build()
                    //).fallbackToDestructiveMigration(false).build() // Changing database structure causes a crash

                    INSTANCE = instance
                }

                return instance
            }
        }
    }
}