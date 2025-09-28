// Location: app/src/main/java/com/neutexai/app/data/model/ApiModels.kt

package com.neutexai.app.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Request Models
data class ImageGenerationRequest(
    val prompt: String,
    val style: String,
    val aspectRatio: String = "1:1",
    val outputFormat: String = "png",
    val negativePrompt: String? = null,
    val referenceImage: String? = null
)

data class ChatRequest(
    val message: String,
    val conversationHistory: List<ConversationEntry> = emptyList()
)

data class ConversationEntry(
    val type: String, // "user" or "assistant"
    val content: String
)

data class CodeGenerationRequest(
    val prompt: String,
    val language: String,
    val codeType: String = "function",
    val complexity: String = "standard"
)

data class ObjectDetectionRequest(
    val imageData: String,
    val confidenceThreshold: Double = 0.4
)

data class SocialMediaRequest(
    val prompt: String,
    val platform: String,
    val captionLength: String = "medium",
    val additionalContext: String? = null,
    val image: String? = null
)

data class DocumentSummaryRequest(
    val textContent: String,
    val summaryLength: String = "medium",
    val summaryStyle: String = "bullet-points",
    val focusArea: String = "general"
)

data class AutomationRequest(
    val description: String,
    val automationType: String = "workflow",
    val complexity: String = "standard"
)

data class VideoGenerationRequest(
    val prompt: String,
    val type: String = "text-to-video"
)

// Response Models
data class GeneratedImageResponse(
    val imageUrl: String,
    val model: String,
    val provider: String,
    val format: String? = null,
    val usedReference: Boolean? = null,
    val fallback: Boolean? = null,
    val warning: String? = null
)

data class ChatResponse(
    val response: String,
    val model: String? = null,
    val provider: String? = null
)

data class CodeGenerationResponse(
    val code: String,
    val provider: String,
    val model: String
)

data class ObjectDetectionResponse(
    val detections: List<DetectionResult>,
    val model: String? = null,
    val provider: String? = null
)

data class SocialMediaResponse(
    val success: Boolean,
    val caption: String,
    val emojis: String,
    val hashtags: String,
    val captionLength: String? = null,
    val provider: String? = null
)

data class DocumentSummaryResponse(
    val success: Boolean,
    val summary: String,
    val keyPoints: List<String>? = null,
    val provider: String? = null,
    val model: String? = null,
    val processingMethod: String? = null,
    val originalLength: Int? = null,
    val chunksProcessed: Int? = null
)

data class AutomationResponse(
    val automation: String,
    val provider: String? = null,
    val model: String? = null
)

data class VideoGenerationResponse(
    val success: Boolean,
    val videoPath: String,
    val seed: Int? = null,
    val provider: String? = null,
    val expiresIn: String? = null,
    val expiresAt: String? = null
)

// Domain Models
@Parcelize
data class DetectionResult(
    val id: Int,
    val `object`: String,
    val confidence: Double,
    val bbox: List<Int>, // [x, y, width, height]
    val color: String
) : Parcelable

@Parcelize
data class SocialMediaContent(
    val id: String,
    val platform: String,
    val content: String,
    val hashtags: List<String>,
    val caption: String = "",
    val emojis: String = "",
    val timestamp: Long
) : Parcelable

@Parcelize
data class DocumentSummary(
    val id: String,
    val originalText: String,
    val summary: String,
    val keyPoints: List<String>,
    val provider: String,
    val timestamp: Long
) : Parcelable

@Parcelize
data class TaskAutomation(
    val id: String,
    val name: String,           // Add this if missing
    val description: String,
    val triggers: List<String>, // Add this if missing
    val actions: List<String>,  // Add this if missing
    val isActive: Boolean,
    val timestamp: Long,
    // Add these new required properties:
    val title: String = name,           // Default to name
    val automationType: String = "Custom", // Default value
    val complexity: String = "Medium"      // Default value
) : Parcelable
@Parcelize
data class GeneratedVideo(
    val id: String,
    val url: String,
    val prompt: String,
    val provider: String = "Mock",
    val timestamp: Long,
    val expiresAt: String? = null,
    // Add these missing properties:
    val duration: Int,
    val thumbnail: String

) : Parcelable

// Update existing GeneratedImage model
@Parcelize
data class GeneratedImage(
    val id: String,
    val url: String,
    val prompt: String,
    val style: String,
    val timestamp: Long,
    val model: String? = null,
    val provider: String? = null,
    val format: String? = null
) : Parcelable

// Update existing ChatMessage model
@Parcelize
data class ChatMessage(
    val id: String = "",
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable

// Update existing GeneratedCode model
@Parcelize
data class GeneratedCode(
    val id: String,
    val code: String,
    val language: String,
    val description: String,
    val timestamp: Long
) : Parcelable