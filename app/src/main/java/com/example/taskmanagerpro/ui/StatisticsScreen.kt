package com.example.taskmanagerpro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskmanagerpro.data.TaskEntity
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

enum class StatsFilter { DAILY, WEEKLY, MONTHLY, ALL_TIME }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: TaskViewModel) {
    var selectedFilter by remember { mutableStateOf(StatsFilter.WEEKLY) }
    val allTasks by viewModel.allTasks.collectAsState()
    
    val filteredTasks = remember(allTasks, selectedFilter) {
        val now = LocalDate.now()
        when (selectedFilter) {
            StatsFilter.DAILY -> allTasks.filter { LocalDate.ofEpochDay(it.date / (24 * 60 * 60 * 1000)) == now }
            StatsFilter.WEEKLY -> allTasks.filter { 
                val date = LocalDate.ofEpochDay(it.date / (24 * 60 * 60 * 1000))
                date.isAfter(now.minusDays(7)) || date.isEqual(now)
            }
            StatsFilter.MONTHLY -> allTasks.filter { 
                val date = LocalDate.ofEpochDay(it.date / (24 * 60 * 60 * 1000))
                date.month == now.month && date.year == now.year
            }
            StatsFilter.ALL_TIME -> allTasks
        }
    }

    val total = filteredTasks.size
    val completed = filteredTasks.count { it.status == "Completed" }
    val pending = total - completed
    val productivity = if (total > 0) (completed.toFloat() / total) * 100 else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Insights", fontWeight = FontWeight.ExtraBold) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                FilterSelector(selectedFilter) { selectedFilter = it }
            }

            item {
                DetailedProductivityCard(productivity, completed, total)
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBox("Pending", pending.toString(), Modifier.weight(1f), Color(0xFFFFDAD6))
                    StatBox("Success Rate", "${productivity.toInt()}%", Modifier.weight(1f), Color(0xFFE2F3E3))
                }
            }

            item {
                CategoryStatsCard(filteredTasks)
            }

            item {
                ActivityChart(filteredTasks, selectedFilter)
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun FilterSelector(selected: StatsFilter, onSelect: (StatsFilter) -> Unit) {
    ScrollableTabRow(
        selectedTabIndex = selected.ordinal,
        edgePadding = 0.dp,
        containerColor = Color.Transparent,
        divider = {},
        indicator = {}
    ) {
        StatsFilter.values().forEach { filter ->
            val isSelected = selected == filter
            Tab(
                selected = isSelected,
                onClick = { onSelect(filter) },
                modifier = Modifier
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Text(
                    text = filter.name.replace("_", " "),
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun DetailedProductivityCard(percentage: Float, completed: Int, total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Overall Progress", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                Text("${percentage.toInt()}%", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black, color = Color.White)
                Text("$completed of $total tasks finished", color = Color.White.copy(alpha = 0.9f))
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                CircularProgressIndicator(
                    progress = { percentage / 100f },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 8.dp,
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
fun StatBox(label: String, value: String, modifier: Modifier, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.Black.copy(alpha = 0.6f))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

@Composable
fun CategoryStatsCard(tasks: List<TaskEntity>) {
    val categories = tasks.groupBy { it.category }.mapValues { it.value.size }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Category Breakdown", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (tasks.isEmpty()) {
                Text("No data available", color = Color.Gray)
            } else {
                categories.forEach { (category, count) ->
                    val progress = count.toFloat() / tasks.size
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(category, style = MaterialTheme.typography.bodyMedium)
                            Text("$count tasks", style = MaterialTheme.typography.labelSmall)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityChart(tasks: List<TaskEntity>, filter: StatsFilter) {
    val modelProducer = remember { CartesianChartModelProducer.build() }
    
    LaunchedEffect(tasks, filter) {
        val counts = when (filter) {
            StatsFilter.WEEKLY -> {
                val dayMap = tasks.groupBy { it.dayOfWeek }
                listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday").map {
                    dayMap[it]?.size?.toFloat() ?: 0f
                }
            }
            else -> listOf(tasks.size.toFloat()) // Simplified for other filters
        }
        
        withContext(Dispatchers.Default) {
            modelProducer.tryRunTransaction {
                columnSeries { series(counts) }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Activity Level", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberColumnCartesianLayer(),
                    startAxis = rememberStartAxis(),
                    bottomAxis = rememberBottomAxis()
                ),
                modelProducer = modelProducer,
                modifier = Modifier.height(180.dp)
            )
        }
    }
}
