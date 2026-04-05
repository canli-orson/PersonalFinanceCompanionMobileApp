package com.example.personalfinancecompanionmobileapp.data.repository

import com.example.personalfinancecompanionmobileapp.data.database.Transaction
import com.example.personalfinancecompanionmobileapp.data.database.TransactionDao
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.Date
import javax.inject.Singleton

@Singleton
class TransactionRepository(
    private val transactionDao: TransactionDao
) {
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()

    suspend fun getTransactionById(id: Long): Transaction? = transactionDao.getTransactionById(id)

    fun getTransactionsByDateRange(startDate: Date, endDate: Date): Flow<List<Transaction>> =
        transactionDao.getTransactionsByDateRange(startDate, endDate)

    fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsByCategory(categoryId)

    suspend fun getTotalIncome(startDate: Date, endDate: Date): BigDecimal =
        transactionDao.getTotalByTypeAndDateRange(TransactionType.INCOME, startDate, endDate) ?: BigDecimal.ZERO

    suspend fun getTotalExpenses(startDate: Date, endDate: Date): BigDecimal =
        transactionDao.getTotalByTypeAndDateRange(TransactionType.EXPENSE, startDate, endDate) ?: BigDecimal.ZERO

    suspend fun getTotalByCategory(categoryId: Long, startDate: Date, endDate: Date): BigDecimal =
        transactionDao.getTotalByCategoryAndDateRange(categoryId, startDate, endDate) ?: BigDecimal.ZERO

    suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: Transaction) =
        transactionDao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.deleteTransaction(transaction)

    suspend fun deleteTransactionById(id: Long) =
        transactionDao.deleteTransactionById(id)
}
