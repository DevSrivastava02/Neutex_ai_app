package com.neutexai.app.presentation.screens.taskautomation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neutexai.app.data.model.TaskAutomation
import com.neutexai.app.data.repository.NeutexRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TaskAutomationViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskAutomationUiState())
    val uiState: StateFlow<TaskAutomationUiState> = _uiState.asStateFlow()

    fun loadTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // For demo purposes, load mock tasks
                val mockTasks = generateMockTasks()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    tasks = mockTasks,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load tasks: ${e.message}"
                )
            }
        }
    }

    fun createTask(name: String, description: String) {
        val newTask = TaskAutomation(
            id = UUID.randomUUID().toString(),
            name = name,
            description = description,
            triggers = listOf("Manual", "Scheduled"),
            actions = listOf("Process", "Notify", "Save"),
            isActive = false,
            timestamp = System.currentTimeMillis()
        )

        val currentTasks = _uiState.value.tasks.toMutableList()
        currentTasks.add(0, newTask)

        _uiState.value = _uiState.value.copy(tasks = currentTasks)
    }

    fun toggleTaskActive(taskId: String) {
        val currentTasks = _uiState.value.tasks.toMutableList()
        val taskIndex = currentTasks.indexOfFirst { it.id == taskId }

        if (taskIndex != -1) {
            val updatedTask = currentTasks[taskIndex].copy(
                isActive = !currentTasks[taskIndex].isActive
            )
            currentTasks[taskIndex] = updatedTask
            _uiState.value = _uiState.value.copy(tasks = currentTasks)
        }
    }

    // NEW METHOD: Delete a task by ID
    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                // Remove task from the current list
                val currentTasks = _uiState.value.tasks.toMutableList()
                val taskIndex = currentTasks.indexOfFirst { it.id == taskId }

                if (taskIndex != -1) {
                    currentTasks.removeAt(taskIndex)
                    _uiState.value = _uiState.value.copy(
                        tasks = currentTasks,
                        isLoading = false,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Task not found"
                    )
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to delete task: ${e.message}"
                )
            }
        }
    }

    // NEW METHOD: Clear error state
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun generateMockTasks(): List<TaskAutomation> {
        return listOf(
            TaskAutomation(
                id = UUID.randomUUID().toString(),
                name = "Daily Report Generation",
                description = "Automatically generate and send daily performance reports every morning at 9 AM",
                triggers = listOf("Schedule: Daily 9:00 AM", "Manual trigger"),
                actions = listOf("Generate report", "Send email", "Save to database"),
                isActive = true,
                timestamp = System.currentTimeMillis() - (24 * 60 * 60 * 1000) // 1 day ago
            ),
            TaskAutomation(
                id = UUID.randomUUID().toString(),
                name = "Social Media Posting",
                description = "Post scheduled content to social media platforms based on content calendar",
                triggers = listOf("Schedule: Mon-Fri 10:00 AM", "Content available"),
                actions = listOf("Format content", "Post to platforms", "Track engagement"),
                isActive = true,
                timestamp = System.currentTimeMillis() - (2 * 24 * 60 * 60 * 1000) // 2 days ago
            ),
            TaskAutomation(
                id = UUID.randomUUID().toString(),
                name = "Data Backup",
                description = "Backup important files and databases to cloud storage weekly",
                triggers = listOf("Schedule: Weekly Sunday 2:00 AM"),
                actions = listOf("Create backup", "Upload to cloud", "Verify integrity", "Send notification"),
                isActive = false,
                timestamp = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000) // 3 days ago
            ),
            TaskAutomation(
                id = UUID.randomUUID().toString(),
                name = "Customer Survey Follow-up",
                description = "Send follow-up surveys to customers after purchase completion",
                triggers = listOf("Purchase completed", "3 days after purchase"),
                actions = listOf("Check purchase status", "Send survey email", "Track responses"),
                isActive = true,
                timestamp = System.currentTimeMillis() - (5 * 24 * 60 * 60 * 1000) // 5 days ago
            )
        )
    }
}

data class TaskAutomationUiState(
    val isLoading: Boolean = false,
    val tasks: List<TaskAutomation> = emptyList(),
    val error: String? = null
)