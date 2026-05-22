package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val billNumber: Int, // Matches customer's bill number
    val type: String, // "ITEM" (for grocery credit) or "PAYMENT" (for repayment)
    val description: String, // e.g. "Dal 1kg, Salt 1 packet" or "Monthly Repayment"
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis()
)
