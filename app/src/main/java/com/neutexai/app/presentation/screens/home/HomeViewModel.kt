package com.neutexai.app.presentation.screens.home



import androidx.lifecycle.ViewModel
import com.neutexai.app.data.model.Feature
import com.neutexai.app.data.repository.NeutexRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _features = MutableStateFlow<List<Feature>>(emptyList())
    val features: StateFlow<List<Feature>> = _features.asStateFlow()

    init {
        loadFeatures()
    }

    private fun loadFeatures() {
        _features.value = repository.getFeatures()
    }

    fun handleVoiceCommand(command: String, onNavigate: (String) -> Unit) {
        val lowercaseCommand = command.lowercase()

        when {
            lowercaseCommand.contains("image") || lowercaseCommand.contains("picture") -> {
                onNavigate("text_to_image")
            }
            lowercaseCommand.contains("chat") || lowercaseCommand.contains("talk") -> {
                onNavigate("chat")
            }
            lowercaseCommand.contains("code") || lowercaseCommand.contains("program") -> {
                onNavigate("code_generator")
            }
            lowercaseCommand.contains("detect") || lowercaseCommand.contains("camera") -> {
                onNavigate("object_detection")
            }
            lowercaseCommand.contains("social") || lowercaseCommand.contains("media") -> {
                onNavigate("social_media")
            }
            lowercaseCommand.contains("document") || lowercaseCommand.contains("summary") -> {
                onNavigate("document_summarizer")
            }
            lowercaseCommand.contains("task") || lowercaseCommand.contains("automat") -> {
                onNavigate("task_automation")
            }
            lowercaseCommand.contains("video") -> {
                onNavigate("text_to_video")
            }
            else -> {
                // Default to chat if command is unclear
                onNavigate("chat")
            }
        }
    }
}