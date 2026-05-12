package com.example.taskmanagerpro.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmanagerpro.receiver.TaskReminderReceiver
import com.example.taskmanagerpro.service.AlarmService
import com.example.taskmanagerpro.ui.theme.TaskManagerProTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class AlarmActivity : ComponentActivity() {

    companion object {
        private const val TAG = "AlarmActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val taskId = intent.getIntExtra("TASK_ID", -1)
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Task Reminder"
        val alarmType = intent.getStringExtra("ALARM_TYPE") ?: "START"

        Log.d(TAG, "Alarm triggered for Task ID: $taskId")

        // Ensure activity shows over lockscreen
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        setContent {
            TaskManagerProTheme {
                AlarmScreen(
                    title = taskTitle,
                    type = alarmType,
                    onStop = {
                        Log.d(TAG, "STOP button pressed")
                        stopAlarmAndFinish()
                    },
                    onSnooze = {
                        Log.d(TAG, "SNOOZE button pressed")
                        snoozeAlarmAndFinish(taskId, taskTitle, alarmType)
                    }
                )
            }
        }
    }

    private fun stopAlarmAndFinish() {
        val stopIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(stopIntent)
        finish()
    }

    private fun snoozeAlarmAndFinish(taskId: Int, title: String, type: String) {
        val snoozeBroadcast = Intent(this, TaskReminderReceiver::class.java).apply {
            action = "ACTION_SNOOZE"
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
            putExtra("ALARM_TYPE", type)
        }
        sendBroadcast(snoozeBroadcast)
        finish()
    }
}

@Composable
fun AlarmScreen(title: String, type: String, onStop: () -> Unit, onSnooze: () -> Unit) {
    val currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
    
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A237E), Color(0xFF000000))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = currentTime,
                fontSize = 80.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = if (type == "START") "TIME TO START" else "TIME TO FINISH",
                fontSize = 18.sp,
                letterSpacing = 4.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.size(120.dp),
                contentColor = Color.White
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(64.dp))
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = title,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onSnooze,
                modifier = Modifier.weight(1f).height(72.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.3f)),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Default.Snooze, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SNOOZE", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onStop,
                modifier = Modifier.weight(1f).height(72.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("STOP", fontWeight = FontWeight.Bold)
            }
        }
    }
}
