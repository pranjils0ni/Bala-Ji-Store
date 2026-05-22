package com.example.data.repository

import com.example.data.database.CustomerDao
import com.example.data.database.TransactionDao
import com.example.data.database.DisputeDao
import com.example.data.models.Customer
import com.example.data.models.Transaction
import com.example.data.models.Dispute
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val customerDao: CustomerDao,
    private val transactionDao: TransactionDao,
    private val disputeDao: DisputeDao
) {
    val allCustomersFlow: Flow<List<Customer>> = customerDao.getAllCustomersFlow()
    val approvedCustomersFlow: Flow<List<Customer>> = customerDao.getApprovedCustomersFlow()
    val pendingCustomersFlow: Flow<List<Customer>> = customerDao.getPendingCustomersFlow()
    val allTransactionsFlow: Flow<List<Transaction>> = transactionDao.getAllTransactionsFlow()
    val allDisputesFlow: Flow<List<Dispute>> = disputeDao.getAllDisputesFlow()

    suspend fun getCustomerByBillNumber(billNo: Int): Customer? =
        customerDao.getCustomerByBillNumber(billNo)

    suspend fun getCustomerByUsername(username: String): Customer? =
        customerDao.getCustomerByUsername(username)

    suspend fun getNextBillNumber(): Int {
        val maxBill = customerDao.getMaxBillNumber() ?: 50 // If empty, we start from 50 so next is 51!
        return maxBill + 1
    }

    suspend fun insertCustomer(customer: Customer): Long =
        customerDao.insertCustomer(customer)

    suspend fun updateCustomer(customer: Customer) =
        customerDao.updateCustomer(customer)

    suspend fun deleteCustomer(customer: Customer) =
        customerDao.deleteCustomer(customer)

    fun getTransactionsForBillFlow(billNo: Int): Flow<List<Transaction>> =
        transactionDao.getTransactionsForBillFlow(billNo)

    suspend fun getTransactionsForBill(billNo: Int): List<Transaction> =
        transactionDao.getTransactionsForBill(billNo)

    suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.deleteTransaction(transaction)

    suspend fun insertDispute(dispute: Dispute): Long =
        disputeDao.insertDispute(dispute)

    suspend fun resolveDispute(id: Int) =
        disputeDao.resolveDispute(id)
}
