package com.example.taskmanagerpro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val date: Long = System.currentTimeMillis(), // For calendar integration
    val startTime: String, // HH:mm
    val endTime: String,   // HH:mm
    val category: String,  // Study, Coding, Health, Fun, Personal
    val priority: String,  // High, Medium, Low
    val status: String,    // Not Started, In Progress, Completed
    val isStartReminderSet: Boolean = false,
    val isEndReminderSet: Boolean = false
)

@Entity(tableName = "day_goals")
data class DayGoalEntity(
    @PrimaryKey val dayOfWeek: String,
    val goal: String
)
