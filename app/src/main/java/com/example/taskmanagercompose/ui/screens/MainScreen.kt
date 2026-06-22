package com.example.taskmanagercompose.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskmanagercompose.ui.screens.calendar.CalendarScreen
import com.example.taskmanagercompose.ui.screens.calendar.CalendarViewModel
import com.example.taskmanagercompose.ui.screens.home.HomeScreen
import com.example.taskmanagercompose.ui.screens.home.HomeViewModel
import com.example.taskmanagercompose.ui.screens.settings.UserSettings
import com.example.taskmanagercompose.ui.screens.settings.UserSettingsScreen
import com.example.taskmanagercompose.ui.screens.tasks.TaskListScreen
import com.example.taskmanagercompose.ui.screens.tasks.TasksViewModel


@Composable
fun MainScreen(
    homeViewModel: HomeViewModel,
    tasksViewModel: TasksViewModel,
    calendarViewModel: CalendarViewModel,
    userSettings: UserSettings
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    // Wheter a redirection from Homepage to Expired has been triggered
    var shouldExpiredOpen by remember { mutableStateOf<Boolean>(false) }

    var navItemList = listOf(
        NavItem("Strona główna", Icons.Filled.Home),
        NavItem("Lista zadań", Icons.AutoMirrored.Filled.List),
        NavItem("Kalendarz", Icons.Filled.DateRange),
        NavItem("Ustawienia", Icons.Filled.Settings)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItemList.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = (selectedTab == index),
                        onClick = {
                            // Clearing taskToPlan after switching Tabs during Planning
                            calendarViewModel.clearPlanningStage()

                            selectedTab = index
                        },
                        icon = { Icon(imageVector = item.icon, contentDescription = "Icon") },
                        label = { Text(text = item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeScreen(
                viewModel = homeViewModel,
                onNavigateToExpiredTasks = {
                    shouldExpiredOpen = true
                    selectedTab = 1
                },
                modifier = Modifier.padding(innerPadding)
            )
            1 -> {
                var taskListTabIndex = 0

                if (shouldExpiredOpen) {
                    taskListTabIndex = 3
                }
                shouldExpiredOpen = false

                TaskListScreen(
                    viewModel = tasksViewModel,
                    modifier = Modifier.padding(innerPadding),
                    onNavigateToCalendar = {
                        selectedTab = 2
                    },
                    calendarViewModel = calendarViewModel,
                    initialTabIndex = taskListTabIndex,
                    userSettings = userSettings
                )
            }
            2 -> CalendarScreen(
                viewModel = calendarViewModel,
                modifier = Modifier.padding(innerPadding),
                userSettings = userSettings
            )
            3 -> UserSettingsScreen(
                userSettings = userSettings,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}