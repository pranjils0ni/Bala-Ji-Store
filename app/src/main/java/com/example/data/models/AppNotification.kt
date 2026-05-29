package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String, // Receiver username, e.g. "ramesh51", or "ALL"
    val title: String,
    val message: String,
    val outstandingAmount: Double = 0.0,
    val isCritical: Boolean = true, // "Khatarnak" / Urgent alert styling in app
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
