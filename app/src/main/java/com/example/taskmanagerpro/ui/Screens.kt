package com.example.taskmanagerpro.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.InsertChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Weekly : Screen("weekly", "Weekly", Icons.Default.ViewWeek)
    object Calendar : Screen("calendar", "Calendar", Icons.Default.CalendarMonth)
    object Statistics : Screen("statistics", "Stats", Icons.Default.InsertChart)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    
    object DayDetail : Screen("day_detail/{date}", "Day Detail") {
        fun createRoute(date: String) = "day_detail/$date"
    }
    object AddTask : Screen("add_task/{date}", "Add Task") {
        fun createRoute(date: String) = "add_task/$date"
    }
    object FocusMode : Screen("focus_mode/{taskId}", "Focus Mode") {
        fun createRoute(taskId: Int) = "focus_mode/$taskId"
    }
}
