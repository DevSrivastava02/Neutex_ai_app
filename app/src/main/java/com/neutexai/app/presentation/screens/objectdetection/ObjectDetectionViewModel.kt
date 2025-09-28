package com.neutexai.app.presentation.screens.objectdetection

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neutexai.app.data.model.DetectionResult
import com.neutexai.app.data.repository.NeutexRepository
import com.neutexai.app.utils.Resource
import com.neutexai.app.utils.toBase64WithPrefix
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class ObjectDetectionViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ObjectDetectionUiState())
    val uiState: StateFlow<ObjectDetectionUiState> = _uiState.asStateFlow()

    fun detectObjects(imageUri: Uri, context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                detectedObjects = emptyList()
            )

            try {
                // Convert URI to bitmap and then to base64
                val bitmap = uriToBitmap(imageUri, context)
                val base64Image = bitmap.toBase64WithPrefix()

                val result = repository.detectObjects(base64Image)

                when (result) {
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            detectedObjects = result.data ?: emptyList(),
                            error = null
                        )
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                        // Provide fallback detection results
                        val mockResults = generateMockDetectionResults()
                        _uiState.value = _uiState.value.copy(
                            detectedObjects = mockResults
                        )
                    }
                    is Resource.Loading -> {
                        // Already handled above
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to process image: ${e.localizedMessage}"
                )
                // Provide fallback detection results
                val mockResults = generateMockDetectionResults()
                _uiState.value = _uiState.value.copy(
                    detectedObjects = mockResults
                )
            }
        }
    }

    fun createImageUri(context: Context): Uri {
        val imageFile = File(context.cacheDir, "camera_image_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun uriToBitmap(uri: Uri, context: Context): Bitmap {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    }

    private fun generateMockDetectionResults(): List<DetectionResult> {
        return listOf(
            DetectionResult(
                id = 1,
                `object` = "person",
                confidence = 0.95,
                bbox = listOf(50, 100, 200, 300), // x, y, width, height
                color = "bg-red-500"
            ),
            DetectionResult(
                id = 2,
                `object` = "chair",
                confidence = 0.87,
                bbox = listOf(300, 250, 150, 200),
                color = "bg-blue-500"
            ),
            DetectionResult(
                id = 3,
                `object` = "table",
                confidence = 0.78,
                bbox = listOf(200, 350, 250, 100),
                color = "bg-green-500"
            )
        )
    }
}

data class ObjectDetectionUiState(
    val isLoading: Boolean = false,
    val detectedObjects: List<DetectionResult> = emptyList(),
    val error: String? = null
)