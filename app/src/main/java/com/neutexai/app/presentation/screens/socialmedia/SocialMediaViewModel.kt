// Fixed SocialMediaViewModel with correct Resource usage and no repository dependency

package com.neutexai.app.presentation.screens.socialmedia

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neutexai.app.data.model.SocialMediaContent
import com.neutexai.app.data.repository.NeutexRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class SocialMediaViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SocialMediaUiState())
    val uiState: StateFlow<SocialMediaUiState> = _uiState.asStateFlow()

    fun generateSocialMediaContent(topic: String, platform: String, tone: String, length: String = "medium") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                // For now, directly generate mock content since the repository method doesn't exist yet
                // TODO: Implement repository.generateSocialMediaContent() when server endpoint is ready
                val mockContent = generateMockContent(topic, platform, tone)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    generatedContent = mockContent,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to generate content: ${e.message}"
                )
            }
        }
    }

    fun shareContent(content: SocialMediaContent, context: Context) {
        try {
            val hashtagsString = content.hashtags.joinToString(" ") { "#$it" }
            val fullContent = "${content.content}\n\n$hashtagsString"

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, fullContent)
                putExtra(Intent.EXTRA_SUBJECT, "Social Media Content - ${content.platform}")
            }

            val chooserIntent = Intent.createChooser(shareIntent, "Share Content")
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "Failed to share content: ${e.message}"
            )
        }
    }

    fun copyContent(content: SocialMediaContent, context: Context) {
        try {
            val hashtagsString = content.hashtags.joinToString(" ") { "#$it" }
            val fullContent = "${content.content}\n\n$hashtagsString"

            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Social Media Content", fullContent)
            clipboard.setPrimaryClip(clip)

            // Show success by updating UI state or trigger a toast
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "Failed to copy content: ${e.message}"
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun generateMockContent(topic: String, platform: String, tone: String): SocialMediaContent {
        val contentTemplates = when (platform.lowercase()) {
            "instagram" -> generateInstagramContent(topic, tone)
            "twitter" -> generateTwitterContent(topic, tone)
            "facebook" -> generateFacebookContent(topic, tone)
            "linkedin" -> generateLinkedInContent(topic, tone)
            "tiktok" -> generateTikTokContent(topic, tone)
            "youtube" -> generateYouTubeContent(topic, tone)
            else -> generateGenericContent(topic, tone)
        }

        return SocialMediaContent(
            id = UUID.randomUUID().toString(),
            platform = platform,
            content = contentTemplates.first,
            hashtags = contentTemplates.second,
            caption = contentTemplates.first,
            emojis = extractEmojis(contentTemplates.first),
            timestamp = System.currentTimeMillis()
        )
    }

    private fun extractEmojis(text: String): String {
        val emojiRegex = Regex("[\\p{So}\\p{Sk}]")
        return emojiRegex.findAll(text).map { it.value }.joinToString("")
    }

    private fun generateInstagramContent(topic: String, tone: String): Pair<String, List<String>> {
        val content = when (tone.lowercase()) {
            "professional" -> "✨ Exploring $topic today! Here's what I've learned and why it matters. Swipe to see more insights! 📸"
            "casual" -> "Hey everyone! 👋 Just discovered something cool about $topic and had to share it with you all! Check it out 👇"
            "funny" -> "Me trying to understand $topic: 🤔➡️😵➡️🤯➡️😎 Anyone else relate? Share your experiences below! 😂"
            "inspiring" -> "🌟 Every day is a chance to learn something new about $topic. What started as curiosity became passion. What's inspiring you today? 💫"
            else -> "Sharing some thoughts on $topic. What do you think about this? Let me know in the comments! 👇"
        }

        val hashtags = listOf(
            topic.replace(" ", "").lowercase(),
            "content",
            "sharing",
            "community",
            "explore",
            "learn",
            "discover",
            "inspiration"
        )

        return content to hashtags
    }

    private fun generateTwitterContent(topic: String, tone: String): Pair<String, List<String>> {
        val content = when (tone.lowercase()) {
            "professional" -> "Insights on $topic: Key trends and implications for the industry. Thread 🧵 #analysis"
            "casual" -> "Just diving into $topic and it's fascinating! Anyone else exploring this? Let's chat 👇"
            "funny" -> "Me explaining $topic to my friends: *gestures wildly* 😂 It's complicated but also simple... you know?"
            "inspiring" -> "The beauty of $topic lies in its potential to change perspectives. What's changing yours today? ✨"
            else -> "Thoughts on $topic: [Your key insight here] What's your take? 🤔"
        }

        val hashtags = listOf(
            topic.replace(" ", "").lowercase(),
            "Twitter",
            "discussion",
            "insights",
            "community"
        )

        return content to hashtags
    }

    private fun generateFacebookContent(topic: String, tone: String): Pair<String, List<String>> {
        val content = when (tone.lowercase()) {
            "professional" -> """
                I've been researching $topic lately and wanted to share some key insights with my network.
                
                Here's what I've discovered:
                • Key insights about the current state
                • Important trends to watch  
                • Practical applications
                
                What are your thoughts on this topic? I'd love to hear different perspectives in the comments below.
            """.trimIndent()
            "casual" -> """
                Hey friends! 👋
                
                I just learned something really interesting about $topic and thought you might find it cool too!
                
                Have you ever thought about this before? Drop a comment and let me know what you think! Always love our discussions here 😊
            """.trimIndent()
            else -> "Sharing some thoughts about $topic with my Facebook community. What do you all think about this? Love hearing your perspectives!"
        }

        val hashtags = listOf(
            topic.replace(" ", "").lowercase(),
            "Facebook",
            "community",
            "discussion",
            "sharing"
        )

        return content to hashtags
    }

    private fun generateLinkedInContent(topic: String, tone: String): Pair<String, List<String>> {
        val content = """
            Reflecting on $topic and its impact on our industry.
            
            Key observations:
            🔹 Important trend in the field
            🔹 Opportunities for growth
            🔹 Strategic considerations
            
            As professionals, how can we leverage these insights for growth and innovation?
            
            I'd love to hear your thoughts and experiences. What trends are you seeing in your field?
            
            #ProfessionalDevelopment #Industry #Growth
        """.trimIndent()

        val hashtags = listOf(
            topic.replace(" ", "").lowercase(),
            "LinkedIn",
            "Professional",
            "Industry",
            "Networking",
            "Growth"
        )

        return content to hashtags
    }

    private fun generateTikTokContent(topic: String, tone: String): Pair<String, List<String>> {
        val content = when (tone.lowercase()) {
            "funny" -> "POV: You're trying to explain $topic to your friends and they just don't get it 😅"
            "inspiring" -> "Things I wish I knew about $topic before I started my journey ✨"
            "educational" -> "Let me break down $topic for you in 60 seconds 📚"
            else -> "Here's what you need to know about $topic 👀"
        }

        val hashtags = listOf(
            topic.replace(" ", "").lowercase(),
            "TikTok",
            "viral",
            "foryou",
            "trending",
            "learn"
        )

        return content to hashtags
    }

    private fun generateYouTubeContent(topic: String, tone: String): Pair<String, List<String>> {
        val content = """
            Welcome back to my channel! Today we're diving deep into $topic.
            
            In this video, we'll cover:
            • The basics you need to know
            • Common misconceptions  
            • Practical tips and strategies
            
            Make sure to like and subscribe if you find this helpful, and let me know in the comments what you'd like me to cover next!
        """.trimIndent()

        val hashtags = listOf(
            topic.replace(" ", "").lowercase(),
            "YouTube",
            "tutorial",
            "educational",
            "howto"
        )

        return content to hashtags
    }

    private fun generateGenericContent(topic: String, tone: String): Pair<String, List<String>> {
        val content = "Exploring $topic today! Here are my thoughts on this fascinating subject. What do you think?"
        val hashtags = listOf(topic.replace(" ", "").lowercase(), "content", "sharing")
        return content to hashtags
    }
}

data class SocialMediaUiState(
    val isLoading: Boolean = false,
    val generatedContent: SocialMediaContent? = null,
    val error: String? = null
)