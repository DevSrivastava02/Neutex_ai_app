package com.neutexai.app.data.repository

import com.neutexai.app.data.model.*
import com.neutexai.app.data.remote.NeutexApiService
import com.neutexai.app.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NeutexRepository @Inject constructor(
    private val apiService: NeutexApiService
) {

    // Updated image generation methods to match server API
    suspend fun generateImage(
        prompt: String,
        style: String,
        aspectRatio: String = "1:1",
        outputFormat: String = "png",
        negativePrompt: String? = null
    ): Resource<GeneratedImage> {
        return withContext(Dispatchers.IO) {
            try {
                val request = ImageGenerationRequest(
                    prompt = prompt,
                    style = style,
                    aspectRatio = aspectRatio,
                    outputFormat = outputFormat,
                    negativePrompt = negativePrompt
                )

                val response = apiService.generateImage(request)

                val generatedImage = GeneratedImage(
                    id = UUID.randomUUID().toString(),
                    url = response.imageUrl,
                    prompt = prompt,
                    style = style,
                    timestamp = System.currentTimeMillis(),
                    model = response.model,
                    provider = response.provider,
                    format = response.format
                )

                Resource.Success(generatedImage)

            } catch (e: Exception) {
                Resource.Error("Failed to generate image: ${e.localizedMessage}")
            }
        }
    }

    suspend fun generateImageStableDiffusion(
        prompt: String,
        style: String,
        aspectRatio: String = "1:1",
        outputFormat: String = "png",
        negativePrompt: String? = null
    ): Resource<GeneratedImage> {
        return withContext(Dispatchers.IO) {
            try {
                val request = ImageGenerationRequest(
                    prompt = prompt,
                    style = style,
                    aspectRatio = aspectRatio,
                    outputFormat = outputFormat,
                    negativePrompt = negativePrompt
                )

                val response = apiService.generateImageStableDiffusion(request)

                val generatedImage = GeneratedImage(
                    id = UUID.randomUUID().toString(),
                    url = response.imageUrl,
                    prompt = prompt,
                    style = style,
                    timestamp = System.currentTimeMillis(),
                    model = response.model,
                    provider = response.provider,
                    format = response.format
                )

                Resource.Success(generatedImage)

            } catch (e: Exception) {
                Resource.Error("Failed to generate image with Stable Diffusion: ${e.localizedMessage}")
            }
        }
    }

    suspend fun generateImageGemini(
        prompt: String,
        style: String,
        aspectRatio: String = "1:1",
        outputFormat: String = "png",
        negativePrompt: String? = null
    ): Resource<GeneratedImage> {
        return withContext(Dispatchers.IO) {
            try {
                val request = ImageGenerationRequest(
                    prompt = prompt,
                    style = style,
                    aspectRatio = aspectRatio,
                    outputFormat = outputFormat,
                    negativePrompt = negativePrompt
                )

                val response = apiService.generateImageGemini(request)

                val generatedImage = GeneratedImage(
                    id = UUID.randomUUID().toString(),
                    url = response.imageUrl,
                    prompt = prompt,
                    style = style,
                    timestamp = System.currentTimeMillis(),
                    model = response.model,
                    provider = response.provider,
                    format = response.format
                )

                Resource.Success(generatedImage)

            } catch (e: Exception) {
                Resource.Error("Failed to generate image with Gemini: ${e.localizedMessage}")
            }
        }
    }

    // Updated chat method to match server API
    fun chatWithAI(
        message: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): Flow<Resource<ChatMessage>> = flow {
        try {
            emit(Resource.Loading())

            val response = apiService.chatWithAI(
                ChatRequest(
                    message = message,
                    conversationHistory = conversationHistory.map {
                        ConversationEntry(
                            type = if (it.isUser) "user" else "assistant",
                            content = it.text
                        )
                    }
                )
            )

            val chatMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                text = response.response,
                isUser = false,
                timestamp = System.currentTimeMillis()
            )

            emit(Resource.Success(chatMessage))

        } catch (e: Exception) {
            emit(Resource.Error("Failed to get AI response: ${e.localizedMessage}"))
        }
    }

    // Updated code generation method to match server API
    fun generateCode(
        prompt: String,
        language: String,
        codeType: String = "function",
        complexity: String = "standard"
    ): Flow<Resource<GeneratedCode>> = flow {
        try {
            emit(Resource.Loading())

            val response = apiService.generateCode(
                CodeGenerationRequest(
                    prompt = prompt,
                    language = language,
                    codeType = codeType,
                    complexity = complexity
                )
            )

            val generatedCode = GeneratedCode(
                id = UUID.randomUUID().toString(),
                code = response.code,
                language = language,
                description = prompt,
                timestamp = System.currentTimeMillis()
            )

            emit(Resource.Success(generatedCode))

        } catch (e: Exception) {
            emit(Resource.Error("Failed to generate code: ${e.localizedMessage}"))
        }
    }

    // Object detection method
    suspend fun detectObjects(imageData: String): Resource<List<DetectionResult>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.detectObjects(
                    ObjectDetectionRequest(
                        imageData = imageData,
                        confidenceThreshold = 0.4
                    )
                )

                Resource.Success(response.detections)

            } catch (e: Exception) {
                Resource.Error("Failed to detect objects: ${e.localizedMessage}")
            }
        }
    }

    // FIXED: Social media content generation
    suspend fun generateSocialContent(
        prompt: String,
        platform: String,
        captionLength: String = "medium"
    ): Resource<SocialMediaContent> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.generateSocialContent(
                    SocialMediaRequest(
                        prompt = prompt,
                        platform = platform,
                        captionLength = captionLength
                    )
                )

                val content = SocialMediaContent(
                    id = UUID.randomUUID().toString(),
                    platform = platform,
                    content = response.caption,  // Fixed: use content parameter
                    hashtags = when (val hashtags = response.hashtags) {
                        is String -> hashtags.split(" ").filter { it.isNotEmpty() }
                        is List<*> -> hashtags.filterIsInstance<String>()
                        else -> emptyList()
                    },
                    caption = response.caption,
                    emojis = response.emojis,
                    timestamp = System.currentTimeMillis()
                )

                Resource.Success(content)

            } catch (e: Exception) {
                Resource.Error("Failed to generate social content: ${e.localizedMessage}")
            }
        }
    }

    // Document summarization
    suspend fun summarizeDocument(
        textContent: String,
        summaryLength: String = "medium",
        summaryStyle: String = "bullet-points",
        focusArea: String = "general"
    ): Resource<DocumentSummary> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.summarizeDocument(
                    DocumentSummaryRequest(
                        textContent = textContent,
                        summaryLength = summaryLength,
                        summaryStyle = summaryStyle,
                        focusArea = focusArea
                    )
                )

                val summary = DocumentSummary(
                    id = UUID.randomUUID().toString(),
                    originalText = textContent,
                    summary = response.summary,
                    keyPoints = response.keyPoints ?: emptyList(),
                    provider = response.provider ?: "Unknown",
                    timestamp = System.currentTimeMillis()
                )

                Resource.Success(summary)

            } catch (e: Exception) {
                Resource.Error("Failed to summarize document: ${e.localizedMessage}")
            }
        }
    }

    // FIXED: Task automation
    suspend fun generateAutomation(
        description: String,
        automationType: String = "workflow",
        complexity: String = "standard"
    ): Resource<TaskAutomation> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.generateAutomation(
                    AutomationRequest(
                        description = description,
                        automationType = automationType,
                        complexity = complexity
                    )
                )

                val automation = TaskAutomation(
                    id = UUID.randomUUID().toString(),
                    name = description,  // Fixed: added missing name parameter
                    title = description,
                    description = response.automation,
                    automationType = automationType,
                    complexity = complexity,
                    triggers = listOf("Manual", "Scheduled", "Event-based"),  // Fixed: added missing triggers
                    actions = listOf("Process", "Execute", "Notify", "Log"),  // Fixed: added missing actions
                    isActive = false,
                    timestamp = System.currentTimeMillis()
                )

                Resource.Success(automation)

            } catch (e: Exception) {
                Resource.Error("Failed to generate automation: ${e.localizedMessage}")
            }
        }
    }

    // FIXED: Video generation
    suspend fun generateVideo(
        prompt: String,
        provider: String = "ltx"
    ): Resource<GeneratedVideo> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.generateVideo(
                    VideoGenerationRequest(
                        prompt = prompt,
                        type = "text-to-video"
                    )
                )

                val video = GeneratedVideo(
                    id = UUID.randomUUID().toString(),
                    url = response.videoPath,
                    prompt = prompt,
                    provider = response.provider ?: "LTX-Video",
                    timestamp = System.currentTimeMillis(),
                    expiresAt = response.expiresAt,
                    duration = 10,  // Fixed: added missing duration parameter with default
                    thumbnail = generateVideoThumbnail(prompt)  // Fixed: added missing thumbnail parameter
                )

                Resource.Success(video)

            } catch (e: Exception) {
                Resource.Error("Failed to generate video: ${e.localizedMessage}")
            }
        }
    }

    // Helper function for video thumbnail generation
    private fun generateVideoThumbnail(prompt: String): String {
        // Generate a relevant thumbnail URL based on prompt keywords
        val promptLower = prompt.lowercase()
        return when {
            promptLower.contains("nature") || promptLower.contains("forest") || promptLower.contains("mountain") ->
                "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800&h=450&fit=crop"
            promptLower.contains("city") || promptLower.contains("urban") || promptLower.contains("building") ->
                "https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=800&h=450&fit=crop"
            promptLower.contains("abstract") || promptLower.contains("art") ->
                "https://images.unsplash.com/photo-1558618666-fbd0c92cd2dc?w=800&h=450&fit=crop"
            promptLower.contains("people") || promptLower.contains("person") ->
                "https://images.unsplash.com/photo-1522202176988-66273c2fd55f?w=800&h=450&fit=crop"
            promptLower.contains("ocean") || promptLower.contains("water") || promptLower.contains("beach") ->
                "https://images.unsplash.com/photo-1505142468610-359e7d316be0?w=800&h=450&fit=crop"
            promptLower.contains("space") || promptLower.contains("star") || promptLower.contains("galaxy") ->
                "https://images.unsplash.com/photo-1446776877081-d282a0f896e2?w=800&h=450&fit=crop"
            else ->
                "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800&h=450&fit=crop"
        }
    }

    suspend fun downloadImage(imageUrl: String) {
        withContext(Dispatchers.IO) {
            // Implement download logic here
            // You can use DownloadManager or create your own download implementation
        }
    }

    fun getFeatures(): List<Feature> {
        return listOf(
            Feature(
                id = "text_to_image",
                title = "Text to Image",
                description = "Generate stunning images from text descriptions using advanced AI",
                icon = "🎨",
                route = "text_to_image",
                gradient = listOf("#667eea", "#764ba2")
            ),
            Feature(
                id = "chat",
                title = "AI Chat Bot",
                description = "Chat with our intelligent AI assistant for any questions",
                icon = "🤖",
                route = "chat",
                gradient = listOf("#f093fb", "#f5576c")
            ),
            Feature(
                id = "code_generator",
                title = "Code Generator",
                description = "Generate code in multiple programming languages",
                icon = "💻",
                route = "code_generator",
                gradient = listOf("#4facfe", "#00f2fe")
            ),
            Feature(
                id = "object_detection",
                title = "Object Detection",
                description = "Detect and identify objects in images using AI",
                icon = "📷",
                route = "object_detection",
                gradient = listOf("#43e97b", "#38f9d7")
            ),
            Feature(
                id = "social_media",
                title = "Social Media",
                description = "Generate engaging social media content and captions",
                icon = "📱",
                route = "social_media",
                gradient = listOf("#fa709a", "#fee140")
            ),
            Feature(
                id = "document_summarizer",
                title = "Document Summarizer",
                description = "Summarize long documents and extract key information",
                icon = "📄",
                route = "document_summarizer",
                gradient = listOf("#a8edea", "#fed6e3")
            ),
            Feature(
                id = "task_automation",
                title = "Task Automation",
                description = "Automate repetitive tasks with AI-powered workflows",
                icon = "⚡",
                route = "task_automation",
                gradient = listOf("#ffecd2", "#fcb69f")
            ),
            Feature(
                id = "text_to_video",
                title = "Text to Video",
                description = "Create videos from text descriptions",
                icon = "🎥",
                route = "text_to_video",
                gradient = listOf("#a8c0ff", "#3f2b96")
            )
        )
    }
}