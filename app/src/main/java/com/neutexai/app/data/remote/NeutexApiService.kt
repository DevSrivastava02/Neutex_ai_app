package com.neutexai.app.data.remote

import com.neutexai.app.data.model.*
import retrofit2.http.*
import okhttp3.MultipartBody

interface NeutexApiService {

    // Image Generation Endpoints
    @POST("api/generate-image")
    suspend fun generateImage(
        @Body request: ImageGenerationRequest
    ): GeneratedImageResponse

    @POST("api/generate-image-sd")
    suspend fun generateImageStableDiffusion(
        @Body request: ImageGenerationRequest
    ): GeneratedImageResponse

    @POST("api/generate-image-gemini")
    suspend fun generateImageGemini(
        @Body request: ImageGenerationRequest
    ): GeneratedImageResponse

    // Chat Endpoint
    @POST("api/chat")
    suspend fun chatWithAI(
        @Body request: ChatRequest
    ): ChatResponse

    // Code Generation Endpoint
    @POST("api/generate-code")
    suspend fun generateCode(
        @Body request: CodeGenerationRequest
    ): CodeGenerationResponse

    // Object Detection Endpoint
    @POST("api/detect-objects")
    suspend fun detectObjects(
        @Body request: ObjectDetectionRequest
    ): ObjectDetectionResponse

    // Social Media Content Generation
    @POST("api/generate-social-content")
    suspend fun generateSocialContent(
        @Body request: SocialMediaRequest
    ): SocialMediaResponse

    // Document Summarization
    @POST("api/summarize-document")
    suspend fun summarizeDocument(
        @Body request: DocumentSummaryRequest
    ): DocumentSummaryResponse

    // Task Automation
    @POST("api/generate-automation")
    suspend fun generateAutomation(
        @Body request: AutomationRequest
    ): AutomationResponse

    // Video Generation
    @POST("api/generate-video-ltx")
    suspend fun generateVideo(
        @Body request: VideoGenerationRequest
    ): VideoGenerationResponse
}
