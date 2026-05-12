package com.example.taskmanagerpro.ui

import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.taskmanagerpro.data.TaskEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    viewModel: TaskViewModel,
    dateString: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val selectedDate = LocalDate.parse(dateString)
    
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    
    // Internal state uses LocalTime (24h format)
    var startTime by remember { mutableStateOf(LocalTime.of(9, 0)) }
    var endTime by remember { mutableStateOf(LocalTime.of(10, 0)) }
    
    var category by remember { mutableStateOf("Personal") }
    var priority by remember { mutableStateOf("Medium") }
    
    val categories = listOf("Study", "Coding", "Health", "Fun", "Personal")
    val priorities = listOf("High", "Medium", "Low")

    // Formatter for UI (12h format with AM/PM)
    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task for ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Start Time Picker
                OutlinedTextField(
                    value = startTime.format(timeFormatter),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Start Time") },
                    leadingIcon = { Icon(Icons.Default.AccessTime, null) },
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            TimePickerDialog(context, { _, hour, minute ->
                                startTime = LocalTime.of(hour, minute)
                            }, startTime.hour, startTime.minute, false).show()
                        },
                    enabled = false, // Disable typing, only click allowed
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = MaterialTheme.shapes.medium
                )
                
                // End Time Picker
                OutlinedTextField(
                    value = endTime.format(timeFormatter),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("End Time") },
                    leadingIcon = { Icon(Icons.Default.AccessTime, null) },
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            TimePickerDialog(context, { _, hour, minute ->
                                endTime = LocalTime.of(hour, minute)
                            }, endTime.hour, endTime.minute, false).show()
                        },
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = MaterialTheme.shapes.medium
                )
            }

            AddTaskDropdownSelector(label = "Category", options = categories, selected = category) { category = it }
            AddTaskDropdownSelector(label = "Priority", options = priorities, selected = priority) { priority = it }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addTask(
                            TaskEntity(
                                title = title,
                                description = description,
                                dayOfWeek = selectedDate.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() },
                                date = selectedDate.toEpochDay() * 24 * 60 * 60 * 1000,
                                // Save as 24h format string for internal consistency
                                startTime = startTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                                endTime = endTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                                category = category,
                                priority = priority,
                                status = "Not Started",
                                isStartReminderSet = true,
                                isEndReminderSet = true
                            ),
                            context
                        )
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("Save Task", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDropdownSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
