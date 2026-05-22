package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "disputes")
data class Dispute(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val transactionId: Int, // Transaction being reported
    val customerBillNumber: Int,
    val customerName: String,
    val comment: String, // Max 100-word comment written by the customer
    val timestamp: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)
