package com.example.personalfinancecompanionmobileapp.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.data.database.Budget
import com.example.personalfinancecompanionmobileapp.data.database.BudgetPeriod
import com.example.personalfinancecompanionmobileapp.data.repository.BudgetRepository
import com.example.personalfinancecompanionmobileapp.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _budgets = MutableStateFlow<List<Budget>>(emptyList())
    val budgets: StateFlow<List<Budget>> = _budgets.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadBudgets()
    }

    private fun loadBudgets() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                budgetRepository.getCurrentBudgets().collect { budgetList ->
                    _budgets.value = budgetList.map { budget ->
                        val spent = calculateSpentAmount(budget.categoryId, budget.startDate, budget.endDate)
                        budget.copy(spent = spent)
                    }
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    private suspend fun calculateSpentAmount(categoryId: Long, startDate: Date, endDate: Date): BigDecimal {
        return try {
            transactionRepository.getTotalByCategory(categoryId, startDate, endDate)
        } catch (e: Exception) {
            BigDecimal.ZERO
        }
    }

    fun addBudget(
        name: String,
        categoryId: Long,
        amount: BigDecimal,
        period: BudgetPeriod
    ) {
        viewModelScope.launch {
            try {
                val (startDate, endDate) = calculateDateRange(period)
                val budget = Budget(
                    name = name,
                    categoryId = categoryId,
                    amount = amount,
                    period = period,
                    startDate = startDate,
                    endDate = endDate
                )
                budgetRepository.insertBudget(budget)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    private fun calculateDateRange(period: BudgetPeriod): Pair<Date, Date> {
        val calendar = Calendar.getInstance()
        val startDate = Date()
        val endDate: Date

        when (period) {
            BudgetPeriod.WEEKLY -> {
                calendar.add(Calendar.DAY_OF_MONTH, 7)
                endDate = calendar.time
            }
            BudgetPeriod.MONTHLY -> {
                calendar.add(Calendar.MONTH, 1)
                endDate = calendar.time
            }
            BudgetPeriod.YEARLY -> {
                calendar.add(Calendar.YEAR, 1)
                endDate = calendar.time
            }
        }

        return Pair(startDate, endDate)
    }

    fun updateBudget(budget: Budget) {
        viewModelScope.launch {
            try {
                budgetRepository.updateBudget(budget)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            try {
                budgetRepository.deleteBudget(budget)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    suspend fun getBudgetByCategory(categoryId: Long): Budget? {
        return try {
            budgetRepository.getBudgetByCategory(categoryId)
        } catch (e: Exception) {
            null
        }
    }

    /** Budget list Flow does not emit when only transactions change; refresh spent amounts. */
    fun refreshBudgetSpending() {
        viewModelScope.launch {
            val current = _budgets.value
            if (current.isEmpty()) return@launch
            _budgets.value = current.map { budget ->
                val spent = calculateSpentAmount(budget.categoryId, budget.startDate, budget.endDate)
                budget.copy(spent = spent)
            }
        }
    }
}
