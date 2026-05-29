package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.models.Customer
import com.example.data.models.Transaction
import com.example.data.models.Dispute
import com.example.data.models.HelpRequest
import com.example.data.models.ChatMessage
import com.example.data.models.AppNotification

@Database(entities = [Customer::class, Transaction::class, Dispute::class, HelpRequest::class, ChatMessage::class, AppNotification::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao
    abstract fun disputeDao(): DisputeDao
    abstract fun helpRequestDao(): HelpRequestDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun appNotificationDao(): AppNotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shree_balaji_store_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
