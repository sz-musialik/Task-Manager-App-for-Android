package com.example.taskmanagercompose.ui.screens.calendar

import java.time.LocalDate

data class CalendarDay(
    val date: LocalDate?,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val tasksCount: Int
)