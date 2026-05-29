package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "dilip" or Customer's username
    val recipient: String, // "dilip" or Customer's username
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
