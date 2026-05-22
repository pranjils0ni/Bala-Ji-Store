package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val billNumber: Int = 0, // 0 if not approved yet, assigned 1-999 upon approval
    val name: String,
    val phone: String,
    val email: String,
    val aadharNumber: String,
    val address: String,
    val companyName: String,
    val isApproved: Boolean = false,
    val username: String = "", // Set by Dilip Choudhary (admin) upon approval
    val password: String = "", // Set by Dilip Choudhary (admin) upon approval
    val registrationDate: Long = System.currentTimeMillis()
) {
    fun getFormattedBillNumber(): String {
        return if (billNumber > 0) String.format("%03d", billNumber) else "N/A"
    }
}
