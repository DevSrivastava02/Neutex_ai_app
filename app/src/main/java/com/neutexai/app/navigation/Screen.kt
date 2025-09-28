package com.neutexai.app.navigation



sealed class Screen(val route: String) {
    object Home : Screen("home")
    object TextToImage : Screen("text_to_image")
    object Chat : Screen("chat")
    object CodeGenerator : Screen("code_generator")

    object ChatHistory : Screen("chat_history")
    object ObjectDetection : Screen("object_detection")
    object SocialMedia : Screen("social_media")
    object DocumentSummarizer : Screen("document_summarizer")
    object TaskAutomation : Screen("task_automation")
    object TextToVideo : Screen("text_to_video")
}
