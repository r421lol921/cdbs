package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class NoteMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatId: Int,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = true,
    val firebaseId: String? = null,
    val isSticker: Boolean = false,
    val replyToId: String? = null,
    val senderId: String? = null
)
