package com.example.personalfinancecompanionmobileapp.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.data.database.Transaction
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import com.example.personalfinancecompanionmobileapp.data.database.Category
import com.example.personalfinancecompanionmobileapp.data.repository.CategoryRepository
import com.example.personalfinancecompanionmobileapp.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _totalIncome = MutableStateFlow(BigDecimal.ZERO)
    val totalIncome: StateFlow<BigDecimal> = _totalIncome.asStateFlow()

    private val _totalExpenses = MutableStateFlow(BigDecimal.ZERO)
    val totalExpenses: StateFlow<BigDecimal> = _totalExpenses.asStateFlow()

    private val _balance = MutableStateFlow(BigDecimal.ZERO)
    val balance: StateFlow<BigDecimal> = _balance.asStateFlow()

    init {
        // Room Flow.collect never completes; never rely on finally after collect for loading state.
        viewModelScope.launch {
            _isLoading.value = true
            try {
                transactionRepository.getAllTransactions().collect { transactionList ->
                    _transactions.value = transactionList
                    calculateTotals()
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { list ->
                _categories.value = list
            }
        }
    }

    /** Data updates from Room Flow; this only recomputes month totals if needed elsewhere. */
    fun refreshTransactions() {
        viewModelScope.launch { calculateTotals() }
    }

    private suspend fun calculateTotals() {
        val now = Date()
        val calendar = java.util.Calendar.getInstance()
        calendar.time = now
        calendar.set(java.util.Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.time

        val income = transactionRepository.getTotalIncome(monthStart, now)
        val expenses = transactionRepository.getTotalExpenses(monthStart, now)

        _totalIncome.value = income
        _totalExpenses.value = expenses
        _balance.value = income - expenses
    }

    fun addTransaction(
        amount: BigDecimal,
        description: String,
        categoryId: Long,
        type: TransactionType,
        date: Date = Date(),
        note: String? = null
    ) {
        viewModelScope.launch {
            try {
                val transaction = Transaction(
                    amount = amount,
                    description = description,
                    categoryId = categoryId,
                    date = date,
                    type = type,
                    note = note
                )
                transactionRepository.insertTransaction(transaction)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                transactionRepository.updateTransaction(transaction)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                transactionRepository.deleteTransaction(transaction)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun getTransactionsByCategory(categoryId: Long) = 
        transactionRepository.getTransactionsByCategory(categoryId)

    fun getTransactionsByDateRange(startDate: Date, endDate: Date) =
        transactionRepository.getTransactionsByDateRange(startDate, endDate)

    suspend fun getTransactionById(id: Long): Transaction? =
        transactionRepository.getTransactionById(id)
}
