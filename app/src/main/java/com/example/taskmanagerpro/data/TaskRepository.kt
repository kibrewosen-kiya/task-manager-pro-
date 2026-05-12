package com.example.taskmanagerpro.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun getTasksForDay(day: String): Flow<List<TaskEntity>> = taskDao.getTasksForDay(day)
    fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()
    
    suspend fun getTaskById(id: Int): TaskEntity? = taskDao.getTaskById(id)

    fun getTasksForDate(startOfDay: Long, endOfDay: Long): Flow<List<TaskEntity>> = 
        taskDao.getTasksForDate(startOfDay, endOfDay)
    
    suspend fun insertTask(task: TaskEntity): Long = taskDao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)

    fun getGoalForDay(day: String): Flow<DayGoalEntity?> = taskDao.getGoalForDay(day)
    suspend fun insertGoal(goal: DayGoalEntity) = taskDao.insertGoal(goal)
}
