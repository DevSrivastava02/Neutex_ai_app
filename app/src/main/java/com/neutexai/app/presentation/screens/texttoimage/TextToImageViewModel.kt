// Location: app/src/main/java/com/neutexai/app/presentation/screens/texttoimage/TextToImageViewModel.kt

package com.neutexai.app.presentation.screens.texttoimage

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neutexai.app.data.model.GeneratedImage
import com.neutexai.app.data.repository.NeutexRepository
import com.neutexai.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TextToImageViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TextToImageUiState())
    val uiState: StateFlow<TextToImageUiState> = _uiState.asStateFlow()

    fun generateImage(
        prompt: String,
        provider: String,
        style: String = "realistic",
        aspectRatio: String = "1:1",
        outputFormat: String = "jpeg",
        negativePrompt: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val result = when (provider) {
                    "Stable Diffusion" -> repository.generateImageStableDiffusion(
                        prompt, style, aspectRatio, outputFormat, negativePrompt
                    )
                    "Gemini" -> repository.generateImageGemini(
                        prompt, style, aspectRatio, outputFormat, negativePrompt
                    )
                    else -> repository.generateImage(
                        prompt, style, aspectRatio, outputFormat, negativePrompt
                    )
                }

                when (result) {
                    is Resource.Success -> {
                        result.data?.let { generatedImage ->
                            // Convert base64 data URL to local file URI for display
                            val displayUri = if (generatedImage.url.startsWith("data:image")) {
                                convertBase64ToFileUri(generatedImage.url)
                            } else {
                                generatedImage.url
                            }

                            val updatedImage = generatedImage.copy(url = displayUri)

                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                generatedImage = updatedImage,
                                error = null
                            )
                        } ?: run {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = "No image data received"
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message ?: "Failed to generate image"
                        )
                    }
                    is Resource.Loading -> {
                        // Already handled above
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error: ${e.localizedMessage}"
                )
            }
        }
    }

    private fun convertBase64ToFileUri(base64DataUrl: String): String {
        return try {
            // Extract base64 data (remove "data:image/jpeg;base64," prefix)
            val base64Data = base64DataUrl.substringAfter("base64,")

            // Decode base64 to byte array
            val imageBytes = Base64.decode(base64Data, Base64.DEFAULT)

            // Create bitmap from bytes
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

            // Save bitmap to temporary file
            val tempFile = File.createTempFile("generated_image_", ".jpg")
            FileOutputStream(tempFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }

            // Return file URI
            tempFile.absolutePath

        } catch (e: Exception) {
            // If conversion fails, return original URL
            base64DataUrl
        }
    }

    fun downloadImage(imageUrl: String, context: Context) {
        viewModelScope.launch {
            try {
                // Create a copy of the image file for downloads
                if (imageUrl.startsWith("/")) {
                    val sourceFile = File(imageUrl)
                    val downloadsDir = File(context.getExternalFilesDir(null), "Downloads")
                    if (!downloadsDir.exists()) downloadsDir.mkdirs()

                    val downloadFile = File(downloadsDir, "neutex_image_${System.currentTimeMillis()}.jpg")
                    sourceFile.copyTo(downloadFile, overwrite = true)

                    _uiState.value = _uiState.value.copy(
                        error = "Image saved to Downloads folder"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to download image: ${e.message}"
                )
            }
        }
    }

    fun shareImage(imageUrl: String, context: Context) {
        try {
            if (imageUrl.startsWith("/")) {
                // Share local file
                val file = File(imageUrl)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "Generated with Neutex AI")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooserIntent = Intent.createChooser(shareIntent, "Share Image")
                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooserIntent)
            } else {
                // Share URL
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Check out this AI-generated image: $imageUrl")
                    putExtra(Intent.EXTRA_SUBJECT, "AI Generated Image")
                }

                val chooserIntent = Intent.createChooser(shareIntent, "Share Image")
                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooserIntent)
            }
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "Failed to share image: ${e.message}"
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearGeneratedImage() {
        _uiState.value = _uiState.value.copy(generatedImage = null)
    }
}

data class TextToImageUiState(
    val isLoading: Boolean = false,
    val generatedImage: GeneratedImage? = null,
    val error: String? = null
)