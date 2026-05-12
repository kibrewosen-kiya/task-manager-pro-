package com.example.taskmanagerpro.ui

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.taskmanagerpro.data.DayGoalEntity
import com.example.taskmanagerpro.data.TaskEntity
import com.example.taskmanagerpro.data.TaskRepository
import com.example.taskmanagerpro.data.ThemePreferences
import com.example.taskmanagerpro.receiver.TaskReminderReceiver
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

data class ProgressStats(
    val total: Int = 0,
    val completed: Int = 0,
    val percentage: Float = 0f
)

class TaskViewModel(private val repository: TaskRepository, private val themePreferences: ThemePreferences) : ViewModel() {

    // Theme Management
    val isDarkMode = themePreferences.isDarkMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setDarkMode(enabled: Boolean?) {
        viewModelScope.launch {
            themePreferences.setDarkMode(enabled)
        }
    }

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val tasksForSelectedDate = _selectedDate.flatMapLatest { date ->
        val startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endOfDay = date.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        repository.getTasksForDate(startOfDay, endOfDay)
    }

    val allTasks = repository.getAllTasks().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Advanced Progress Calculations
    val dailyProgress = allTasks.map { tasks ->
        val today = LocalDate.now()
        calculateStats(tasks.filter { isSameDate(it.date, today) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressStats())

    val weeklyProgress = allTasks.map { tasks ->
        val now = LocalDate.now()
        val startOfWeek = now.minusDays(now.dayOfWeek.value.toLong() - 1)
        calculateStats(tasks.filter { 
            val date = LocalDate.ofEpochDay(it.date / (24 * 60 * 60 * 1000))
            !date.isBefore(startOfWeek) && !date.isAfter(now)
        })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressStats())

    val monthlyProgress = allTasks.map { tasks ->
        val now = LocalDate.now()
        calculateStats(tasks.filter { 
            val date = LocalDate.ofEpochDay(it.date / (24 * 60 * 60 * 1000))
            date.month == now.month && date.year == now.year
        })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressStats())

    // All-time productivity (Original requested stats)
    val totalTasks = allTasks.map { it.size }
    val completedTasks = allTasks.map { it.count { task -> task.status == "Completed" } }
    val pendingTasks = allTasks.map { it.count { task -> task.status != "Completed" } }
    val productivityPercentage = allTasks.map {
        if (it.isEmpty()) 0f else (it.count { task -> task.status == "Completed" }.toFloat() / it.size) * 100
    }

    private fun calculateStats(filteredTasks: List<TaskEntity>): ProgressStats {
        val total = filteredTasks.size
        if (total == 0) return ProgressStats()
        val completed = filteredTasks.count { it.status == "Completed" }
        return ProgressStats(
            total = total,
            completed = completed,
            percentage = (completed.toFloat() / total) * 100
        )
    }

    private fun isSameDate(timestamp: Long, target: LocalDate): Boolean {
        val date = LocalDate.ofEpochDay(timestamp / (24 * 60 * 60 * 1000))
        return date == target
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun addTask(task: TaskEntity, context: Context) {
        viewModelScope.launch {
            val id = repository.insertTask(task)
            val savedTask = task.copy(id = id.toInt())
            scheduleAllAlarms(context, savedTask)
        }
    }

    fun updateTask(task: TaskEntity, context: Context) {
        viewModelScope.launch {
            repository.updateTask(task)
            scheduleAllAlarms(context, task)
        }
    }

    fun deleteTask(task: TaskEntity, context: Context) {
        viewModelScope.launch {
            repository.deleteTask(task)
            cancelAllAlarms(context, task)
        }
    }

    private fun scheduleAllAlarms(context: Context, task: TaskEntity) {
        if (task.status == "Completed") {
            cancelAllAlarms(context, task)
            return
        }

        if (task.startTime.isNotBlank()) {
            scheduleAlarm(context, task, task.startTime, "START", 1000)
        }
        if (task.endTime.isNotBlank()) {
            scheduleAlarm(context, task, task.endTime, "END", 2000)
        }
    }

    private fun scheduleAlarm(context: Context, task: TaskEntity, timeStr: String, type: String, requestOffset: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            putExtra("TASK_ID", task.id)
            putExtra("TASK_TITLE", task.title)
            putExtra("ALARM_TYPE", type)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context, task.id + requestOffset, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val formatter = DateTimeFormatter.ofPattern("HH:mm")
            val localTime = LocalTime.parse(timeStr, formatter)
            val taskDate = LocalDate.ofEpochDay(task.date / (24 * 60 * 60 * 1000))
            val alarmDateTime = LocalDateTime.of(taskDate, localTime)

            val triggerAt = alarmDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            if (triggerAt > System.currentTimeMillis()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            } else {
                alarmManager.cancel(pendingIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun cancelAllAlarms(context: Context, task: TaskEntity) {
        cancelAlarm(context, task, 1000)
        cancelAlarm(context, task, 2000)
    }

    private fun cancelAlarm(context: Context, task: TaskEntity, requestOffset: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, task.id + requestOffset, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun getGoalForDay(day: String) = repository.getGoalForDay(day)

    fun saveGoal(day: String, goal: String) {
        viewModelScope.launch {
            repository.insertGoal(DayGoalEntity(day, goal))
        }
    }
}

class TaskViewModelFactory(private val repository: TaskRepository, private val themePreferences: ThemePreferences) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository, themePreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
