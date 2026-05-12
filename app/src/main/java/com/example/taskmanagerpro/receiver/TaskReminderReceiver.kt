package com.example.taskmanagerpro.receiver

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log
import com.example.taskmanagerpro.data.AppDatabase
import com.example.taskmanagerpro.data.TaskRepository
import com.example.taskmanagerpro.service.AlarmService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskReminderReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "TaskReminderReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val taskId = intent.getIntExtra("TASK_ID", -1)
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Task Alarm"
        val alarmType = intent.getStringExtra("ALARM_TYPE") ?: "START"

        Log.d(TAG, "onReceive: action = $action, taskId = $taskId")

        when (action) {
            "ACTION_STOP_ALARM" -> {
                Log.d(TAG, "Handling ACTION_STOP_ALARM broadcast")
                val serviceIntent = Intent(context, AlarmService::class.java).apply {
                    this.action = AlarmService.ACTION_STOP_ALARM
                }
                context.startService(serviceIntent)
                // Also clear notification manually as a backup
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.cancel(1001) // Using fixed NOTIFICATION_ID from AlarmService
            }
            "ACTION_SNOOZE" -> {
                Log.d(TAG, "Handling ACTION_SNOOZE broadcast")
                val stopServiceIntent = Intent(context, AlarmService::class.java).apply {
                    this.action = AlarmService.ACTION_STOP_ALARM
                }
                context.startService(stopServiceIntent)
                snoozeAlarm(context, taskId, taskTitle, alarmType)
            }
            "ACTION_MARK_DONE" -> {
                Log.d(TAG, "Handling ACTION_MARK_DONE broadcast")
                val stopServiceIntent = Intent(context, AlarmService::class.java).apply {
                    this.action = AlarmService.ACTION_STOP_ALARM
                }
                context.startService(stopServiceIntent)
                markTaskAsDone(context, taskId)
            }
            else -> {
                Log.d(TAG, "Triggering new alarm via AlarmService")
                val serviceIntent = Intent(context, AlarmService::class.java).apply {
                    this.action = AlarmService.ACTION_START_ALARM
                    putExtra("TASK_ID", taskId)
                    putExtra("TASK_TITLE", taskTitle)
                    putExtra("ALARM_TYPE", alarmType)
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            }
        }
    }

    private fun snoozeAlarm(context: Context, taskId: Int, title: String, type: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
            putExtra("ALARM_TYPE", type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, taskId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = SystemClock.elapsedRealtime() + (5 * 60 * 1000)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun markTaskAsDone(context: Context, taskId: Int) {
        val database = AppDatabase.getDatabase(context)
        val repository = TaskRepository(database.taskDao())
        CoroutineScope(Dispatchers.IO).launch {
            repository.getTaskById(taskId)?.let {
                repository.updateTask(it.copy(status = "Completed"))
            }
        }
    }
}
