// Location: app/src/main/java/com/neutexai/app/presentation/screens/texttovideo/TextToVideoViewModel.kt

package com.neutexai.app.presentation.screens.texttovideo

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neutexai.app.data.model.GeneratedVideo
import com.neutexai.app.data.repository.NeutexRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TextToVideoViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TextToVideoUiState())
    val uiState: StateFlow<TextToVideoUiState> = _uiState.asStateFlow()

    fun generateVideo(prompt: String, style: String, duration: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                // For demo purposes, generate mock video
                val mockVideo = generateMockVideo(prompt, style, duration)

                // Simulate longer processing time for video generation
                kotlinx.coroutines.delay(3000)

                // Add new video to the list instead of replacing
                val updatedVideos = listOf(mockVideo) + _uiState.value.generatedVideos

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    generatedVideos = updatedVideos,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to generate video: ${e.message}"
                )
            }
        }
    }

    fun downloadVideo(videoUrl: String) {
        viewModelScope.launch {
            try {
                // Implementation for downloading video
                // In a real app, you would handle the download process here
                _uiState.value = _uiState.value.copy(
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to download video: ${e.message}"
                )
            }
        }
    }

    fun shareVideo(videoUrl: String, context: Context) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Check out this AI-generated video: $videoUrl")
                putExtra(Intent.EXTRA_SUBJECT, "AI Generated Video")
            }

            val chooserIntent = Intent.createChooser(shareIntent, "Share Video")
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "Failed to share video: ${e.message}"
            )
        }
    }

    private fun generateMockVideo(prompt: String, style: String, duration: Int): GeneratedVideo {
        // Mock thumbnail URL - in a real app, this would come from your API
        val thumbnailUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800&h=450&fit=crop"
        val videoUrl = "https://sample-videos.com/zip/10/mp4/SampleVideo_1280x720_1mb.mp4"

        return GeneratedVideo(
            id = UUID.randomUUID().toString(),
            url = videoUrl,
            prompt = prompt,
            duration = duration,
            thumbnail = thumbnailUrl,
            timestamp = System.currentTimeMillis()
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class TextToVideoUiState(
    val isLoading: Boolean = false,
    val generatedVideos: List<GeneratedVideo> = emptyList(),
    val error: String? = null
)