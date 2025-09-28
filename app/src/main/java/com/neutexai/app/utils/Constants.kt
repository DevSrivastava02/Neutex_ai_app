package com.neutexai.app.utils

object Constants {
    // Network Configuration
    const val BASE_URL = "http://10.0.2.2:3001/" // Your Node.js server URL

    // Image Styles (Updated to match your server)
    val IMAGE_STYLES = listOf(
        "Realistic" to "realistic",
        "Artistic" to "artistic",
        "Cartoon" to "cartoon",
        "Abstract" to "abstract",
        "Cinematic" to "cinematic",
        "3D Render" to "3d",
        "Oil Painting" to "oil-painting",
        "Watercolor" to "watercolor"
    )

    // Aspect Ratios (New - needed for image generation)
    val ASPECT_RATIOS = listOf(
        "Square" to "1:1",
        "Landscape" to "16:9",
        "Portrait" to "9:16",
        "Classic" to "4:3"
    )

    // Output Formats (New - needed for image generation)
    val OUTPUT_FORMATS = listOf(
        "PNG" to "png",
        "JPEG" to "jpeg",
        "WebP" to "webp"
    )

    // Programming Languages (Updated with server-compatible values)
    val PROGRAMMING_LANGUAGES = listOf(
        "Python" to "python",
        "JavaScript" to "javascript",
        "Java" to "java",
        "Kotlin" to "kotlin",
        "Swift" to "swift",
        "C++" to "cpp",
        "C#" to "csharp",
        "Go" to "go",
        "Rust" to "rust",
        "TypeScript" to "typescript",
        "PHP" to "php",
        "Ruby" to "ruby",
        "React" to "react",
        "HTML/CSS" to "html",
        "Dart" to "dart"
    )

    // Code Types (New - for code generation)
    val CODE_TYPES = listOf(
        "Function" to "function",
        "Class" to "class",
        "Component" to "component",
        "Algorithm" to "algorithm",
        "API" to "api",
        "Utility" to "utility"
    )

    // Code Complexity Levels (New - for code generation)
    val COMPLEXITY_LEVELS = listOf(
        "Simple" to "simple",
        "Standard" to "standard",
        "Comprehensive" to "comprehensive"
    )

    // Social Media Platforms (Updated to match server)
    val SOCIAL_PLATFORMS = listOf(
        "Instagram" to "instagram",
        "Twitter" to "twitter",
        "Facebook" to "facebook",
        "LinkedIn" to "linkedin",
        "TikTok" to "tiktok",
        "YouTube" to "youtube"
    )

    // Caption Length Options (New - for social media)
    val CAPTION_LENGTHS = listOf(
        "Short" to "short",
        "Medium" to "medium",
        "Long" to "long"
    )

    // Document Summary Options (New - for document summarizer)
    val SUMMARY_LENGTHS = listOf(
        "Short" to "short",
        "Medium" to "medium",
        "Long" to "long",
        "Detailed" to "detailed"
    )

    val SUMMARY_STYLES = listOf(
        "Bullet Points" to "bullet-points",
        "Paragraph" to "paragraph",
        "Executive" to "executive",
        "Academic" to "academic"
    )

    val FOCUS_AREAS = listOf(
        "General" to "general",
        "Key Findings" to "key-findings",
        "Action Items" to "action-items",
        "Technical" to "technical",
        "Business" to "business"
    )

    // Automation Types (New - for task automation)
    val AUTOMATION_TYPES = listOf(
        "Workflow" to "workflow",
        "Script" to "script",
        "Integration" to "integration",
        "Schedule" to "schedule",
        "Event" to "event",
        "Data" to "data"
    )

    // Video Generation Providers (New - for video generation)
    val VIDEO_PROVIDERS = listOf(
        "LTX Video" to "ltx"
    )

    // File Types
    val SUPPORTED_IMAGE_TYPES = listOf("jpg", "jpeg", "png", "gif", "webp")
    val SUPPORTED_DOCUMENT_TYPES = listOf("pdf", "docx", "txt", "rtf", "html", "csv", "xlsx")
    val SUPPORTED_AUDIO_TYPES = listOf("mp3", "wav", "m4a", "aac")
    val SUPPORTED_VIDEO_TYPES = listOf("mp4", "avi", "mov", "mkv")

    // Animation Durations
    const val ANIMATION_DURATION_SHORT = 300
    const val ANIMATION_DURATION_MEDIUM = 600
    const val ANIMATION_DURATION_LONG = 1000

    // Request Codes
    const val CAMERA_PERMISSION_REQUEST = 100
    const val STORAGE_PERMISSION_REQUEST = 101
    const val MICROPHONE_PERMISSION_REQUEST = 102
    const val READ_EXTERNAL_STORAGE_REQUEST = 103
    const val WRITE_EXTERNAL_STORAGE_REQUEST = 104

    // Database
    const val DATABASE_NAME = "neutex_database"
    const val DATABASE_VERSION = 1

    // Preferences
    const val PREFS_NAME = "neutex_prefs"
    const val PREF_THEME_MODE = "theme_mode"
    const val PREF_LANGUAGE = "language"
    const val PREF_ONBOARDING_COMPLETE = "onboarding_complete"

    // Network
    const val NETWORK_TIMEOUT = 60L // seconds
    const val RETRY_COUNT = 3

    // Limits
    const val MAX_PROMPT_LENGTH = 2000
    const val MAX_IMAGE_SIZE_MB = 10
    const val MAX_DOCUMENT_SIZE_MB = 50
    const val MAX_CONVERSATION_HISTORY = 20

    // Default Values
    const val DEFAULT_IMAGE_STYLE = "realistic"
    const val DEFAULT_ASPECT_RATIO = "1:1"
    const val DEFAULT_OUTPUT_FORMAT = "png"
    const val DEFAULT_PROGRAMMING_LANGUAGE = "python"
    const val DEFAULT_CODE_TYPE = "function"
    const val DEFAULT_COMPLEXITY = "standard"
    const val DEFAULT_SOCIAL_PLATFORM = "instagram"
    const val DEFAULT_CAPTION_LENGTH = "medium"
    const val DEFAULT_SUMMARY_LENGTH = "medium"
    const val DEFAULT_SUMMARY_STYLE = "bullet-points"
    const val DEFAULT_FOCUS_AREA = "general"
    const val DEFAULT_AUTOMATION_TYPE = "workflow"
    const val DEFAULT_VIDEO_PROVIDER = "ltx"

    // Error Messages
    const val ERROR_NETWORK = "Network error. Please check your connection and try again."
    const val ERROR_SERVER = "Server error. Please try again later."
    const val ERROR_INVALID_INPUT = "Please provide valid input."
    const val ERROR_PERMISSION_DENIED = "Permission denied. Please grant the required permission."
    const val ERROR_FILE_TOO_LARGE = "File is too large. Please select a smaller file."
    const val ERROR_UNSUPPORTED_FORMAT = "Unsupported file format."

    // Success Messages
    const val SUCCESS_IMAGE_GENERATED = "Image generated successfully!"
    const val SUCCESS_CODE_GENERATED = "Code generated successfully!"
    const val SUCCESS_DOCUMENT_SUMMARIZED = "Document summarized successfully!"
    const val SUCCESS_AUTOMATION_CREATED = "Automation created successfully!"
    const val SUCCESS_VIDEO_GENERATED = "Video generated successfully!"
    const val SUCCESS_FILE_DOWNLOADED = "File downloaded successfully!"
    const val SUCCESS_CONTENT_SHARED = "Content shared successfully!"
}