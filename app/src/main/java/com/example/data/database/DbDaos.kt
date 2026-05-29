package com.example.data.database

import androidx.room.*
import com.example.data.models.Customer
import com.example.data.models.Transaction
import com.example.data.models.Dispute
import com.example.data.models.HelpRequest
import com.example.data.models.ChatMessage
import com.example.data.models.AppNotification
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY id DESC")
    fun getAllCustomersFlow(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE isApproved = 1 ORDER BY billNumber ASC")
    fun getApprovedCustomersFlow(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE isApproved = 0 ORDER BY registrationDate DESC")
    fun getPendingCustomersFlow(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE billNumber = :billNo AND isApproved = 1 LIMIT 1")
    suspend fun getCustomerByBillNumber(billNo: Int): Customer?

    @Query("SELECT * FROM customers WHERE username = :username LIMIT 1")
    suspend fun getCustomerByUsername(username: String): Customer?

    @Query("SELECT MAX(billNumber) FROM customers WHERE isApproved = 1")
    suspend fun getMaxBillNumber(): Int?

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun getCustomersCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Update
    suspend fun updateCustomer(customer: Customer)

    @Delete
    suspend fun deleteCustomer(customer: Customer)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE billNumber = :billNo ORDER BY timestamp DESC")
    fun getTransactionsForBillFlow(billNo: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE billNumber = :billNo ORDER BY timestamp DESC")
    suspend fun getTransactionsForBill(billNo: Int): List<Transaction>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
}

@Dao
interface DisputeDao {
    @Query("SELECT * FROM disputes ORDER BY timestamp DESC")
    fun getAllDisputesFlow(): Flow<List<Dispute>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDispute(dispute: Dispute): Long

    @Update
    suspend fun updateDispute(dispute: Dispute)

    @Query("UPDATE disputes SET isResolved = 1 WHERE id = :id")
    suspend fun resolveDispute(id: Int)
}

@Dao
interface HelpRequestDao {
    @Query("SELECT * FROM help_requests ORDER BY timestamp DESC")
    fun getAllHelpRequestsFlow(): Flow<List<HelpRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHelpRequest(helpRequest: HelpRequest): Long

    @Query("UPDATE help_requests SET isResolved = 1 WHERE id = :id")
    suspend fun resolveHelpRequest(id: Int)

    @Query("DELETE FROM help_requests WHERE id = :id")
    suspend fun deleteHelpRequest(id: Int)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()
}

@Dao
interface AppNotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<AppNotification>>

    @Query("SELECT * FROM app_notifications WHERE username = :username OR username = 'ALL' ORDER BY timestamp DESC")
    fun getNotificationsForUserFlow(username: String): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification): Long

    @Query("UPDATE app_notifications SET isRead = 1 WHERE username = :username OR username = 'ALL'")
    suspend fun markAllAsReadForUser(username: String)

    @Query("DELETE FROM app_notifications")
    suspend fun deleteAllNotifications()
}

