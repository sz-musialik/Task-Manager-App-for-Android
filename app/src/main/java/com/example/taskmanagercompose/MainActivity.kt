package com.example.taskmanagercompose

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Scaffold
import com.example.taskmanagercompose.data.local.TaskDatabase
import com.example.taskmanagercompose.data.local.TaskEntity
import com.example.taskmanagercompose.domain.model.TaskStatus
import com.example.taskmanagercompose.ui.screens.MainScreen
import com.example.taskmanagercompose.ui.screens.calendar.CalendarViewModel
import com.example.taskmanagercompose.ui.screens.home.HomeViewModel
import com.example.taskmanagercompose.ui.screens.settings.UserSettings
import com.example.taskmanagercompose.ui.screens.tasks.TaskListScreen
import com.example.taskmanagercompose.ui.screens.tasks.TasksViewModel
import com.example.taskmanagercompose.ui.theme.TaskManagerComposeTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = TaskDatabase.getInstance(this)
        val dao = database.taskDao()
        val userSettings = UserSettings(applicationContext)

        val homeViewModel = HomeViewModel(dao, userSettings)
        val tasksViewModel = TasksViewModel(dao)
        val calendarViewModel = CalendarViewModel(dao)

        setContent {
            val systemInDark = androidx.compose.foundation.isSystemInDarkTheme()

            val useDarkTheme = when (userSettings.themeMode) {
                1 -> false
                2 -> true
                else -> systemInDark
            }

            TaskManagerComposeTheme(darkTheme = useDarkTheme) {
                MainScreen(
                    homeViewModel = homeViewModel,
                    tasksViewModel = tasksViewModel,
                    calendarViewModel = calendarViewModel,
                    userSettings = userSettings,
                )
            }
        }
    }
}