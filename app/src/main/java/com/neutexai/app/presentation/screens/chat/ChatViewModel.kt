// Location: app/src/main/java/com/neutexai/app/presentation/screens/chat/ChatViewModel.kt
package com.neutexai.app.presentation.screens.chat

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neutexai.app.data.repository.NeutexRepository
import com.neutexai.app.data.model.ChatMessage
import com.neutexai.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class Conversation(
    val id: String,
    val title: String,
    val messages: List<ChatMessage>,
    val timestamp: Long,
    val lastMessage: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: NeutexRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // In-memory conversation storage
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _currentConversationId = MutableStateFlow<String?>(null)
    val currentConversationId: StateFlow<String?> = _currentConversationId.asStateFlow()

    fun sendMessage(content: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                // Add user message immediately
                val userMessage = ChatMessage(
                    text = content,
                    isUser = true,
                    timestamp = System.currentTimeMillis()
                )
                _messages.value = _messages.value + userMessage

                // Save conversation
                saveCurrentConversation()

                // Call repository with current conversation context
                repository.chatWithAI(content, _messages.value)
                    .catch { exception ->
                        _error.value = exception.message ?: "Unknown error occurred"
                        _isLoading.value = false
                    }
                    .collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                _isLoading.value = true
                            }
                            is Resource.Success -> {
                                val aiMessage = resource.data
                                if (aiMessage != null) {
                                    _messages.value = _messages.value + aiMessage
                                    saveCurrentConversation()
                                }
                                _isLoading.value = false
                            }
                            is Resource.Error -> {
                                _error.value = resource.message ?: "Failed to get AI response"
                                _isLoading.value = false
                            }
                        }
                    }
            } catch (e: Exception) {
                _error.value = e.message ?: "An unexpected error occurred"
                _isLoading.value = false
            }
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
        _error.value = null
        saveCurrentConversation()
    }

    fun newConversation() {
        _messages.value = emptyList()
        _error.value = null
        _currentConversationId.value = UUID.randomUUID().toString()
    }

    fun loadConversation(conversationId: String?) {
        conversationId?.let { id ->
            val conversation = _conversations.value.find { it.id == id }
            conversation?.let {
                _currentConversationId.value = id
                _messages.value = it.messages
                _error.value = null
            }
        }
    }

    private fun saveCurrentConversation() {
        val currentId = _currentConversationId.value ?: UUID.randomUUID().toString()
        val currentMessages = _messages.value

        if (currentMessages.isNotEmpty()) {
            val title = generateConversationTitle(currentMessages)
            val lastMessage = currentMessages.lastOrNull()?.text ?: ""

            val conversation = Conversation(
                id = currentId,
                title = title,
                messages = currentMessages,
                timestamp = currentMessages.firstOrNull()?.timestamp ?: System.currentTimeMillis(),
                lastMessage = lastMessage,
                updatedAt = System.currentTimeMillis()
            )

            val updatedConversations = _conversations.value.toMutableList()
            val existingIndex = updatedConversations.indexOfFirst { it.id == currentId }

            if (existingIndex >= 0) {
                updatedConversations[existingIndex] = conversation
            } else {
                updatedConversations.add(0, conversation)
            }

            _conversations.value = updatedConversations
            _currentConversationId.value = currentId
        }
    }

    private fun generateConversationTitle(messages: List<ChatMessage>): String {
        val firstUserMessage = messages.firstOrNull { it.isUser }?.text
        return when {
            firstUserMessage.isNullOrBlank() -> "New Conversation"
            firstUserMessage.length <= 30 -> firstUserMessage
            else -> firstUserMessage.take(30) + "..."
        }
    }

    fun deleteConversation(conversationId: String) {
        _conversations.value = _conversations.value.filter { it.id != conversationId }
        if (_currentConversationId.value == conversationId) {
            newConversation()
        }
    }

    fun renameConversation(conversationId: String, newTitle: String) {
        val updatedConversations = _conversations.value.map { conversation ->
            if (conversation.id == conversationId) {
                conversation.copy(title = newTitle)
            } else {
                conversation
            }
        }
        _conversations.value = updatedConversations
    }

    // Placeholder methods for future database implementation
    fun exportConversation(context: Context, conversationId: String): Uri? {
        // TODO: Implement export functionality
        return null
    }

    fun importConversations(context: Context, uri: Uri) {
        // TODO: Implement import functionality
    }

    fun clearError() {
        _error.value = null
    }

    // Missing methods referenced in screens
    fun startNewConversation() {
        newConversation()
    }

    fun updateConversationTitle(conversationId: String, newTitle: String) {
        renameConversation(conversationId, newTitle)
    }

    fun exportSingleConversation(context: Context, conversationId: String) {
        // TODO: Implement single conversation export
        // For now, just a placeholder
    }

    fun exportAllConversations(context: Context, format: ExportFormat) {
        // TODO: Implement all conversations export
        // For now, just a placeholder
    }
}

// Export format enum for future implementation
enum class ExportFormat {
    JSON, CSV, TXT
}