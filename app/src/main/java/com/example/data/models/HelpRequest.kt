package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "help_requests")
data class HelpRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneOrBill: String,
    val issueType: String, // "PASSWORD_RESET", "LEDGER_DISCREPANCY", "OTHER"
    val comment: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)
