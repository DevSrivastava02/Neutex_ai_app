// Location: app/src/main/java/com/neutexai/app/data/model/Feature.kt

package com.neutexai.app.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Feature(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val route: String,
    val gradient: List<String> = listOf("#4F46E5", "#7C3AED"),
    val isComingSoon: Boolean = false
) : Parcelable

// Generic API Response - NO @Parcelize for generic types
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String = "",
    val error: String? = null
)

// Legacy response models for backward compatibility (if needed)
@Parcelize
data class ChatMessageResponse(
    val success: Boolean,
    val data: ChatMessage? = null,
    val message: String = "",
    val error: String? = null
) : Parcelable

@Parcelize
data class GeneratedCodeResponse(
    val success: Boolean,
    val data: GeneratedCode? = null,
    val message: String = "",
    val error: String? = null
) : Parcelable

// Note: GeneratedImage, ChatMessage, and GeneratedCode are defined in ApiModels.kt
// to avoid duplication errors