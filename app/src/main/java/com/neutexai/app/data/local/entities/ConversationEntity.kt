package com.neutexai.app.data.local.entities



import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val timestamp: Long,
    val preview: String,
    val messageCount: Int,
    val isArchived: Boolean = false
)