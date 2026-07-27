package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val listingId: Long,
    val sellerName: String,
    val sellerAvatar: String,
    val listingTitle: String,
    val messageText: String,
    val timestamp: String,
    val isFromUser: Boolean
)
