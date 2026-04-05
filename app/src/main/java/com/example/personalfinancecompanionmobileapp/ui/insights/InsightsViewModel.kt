package com.example.personalfinancecompanionmobileapp.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.data.database.Transaction
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import com.example.personalfinancecompanionmobileapp.data.repository.TransactionRepository
import com.example.personalfinancecompanionmobileapp.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _insightsData = MutableStateFlow<InsightsData?>(null)
    val insightsData: StateFlow<InsightsData?> = _insightsData.asStateFlow()

    private val _selectedPeriod = MutableStateFlow(InsightPeriod.THIS_MONTH)
    val selectedPeriod: StateFlow<InsightPeriod> = _selectedPeriod.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadInsights() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val period = _selectedPeriod.value
                val insights = generateInsights(period)
                _insightsData.value = insights
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun changePeriod(period: InsightPeriod) {
        _selectedPeriod.value = period
        loadInsights()
    }

    private suspend fun generateInsights(period: InsightPeriod): InsightsData {
        val (startDate, endDate) = getDateRangeForPeriod(period)
        
        // Get transactions for the period
        val transactionList =
            transactionRepository.getTransactionsByDateRange(startDate, endDate).first()
        
        // Calculate basic metrics
        val totalIncome = transactionRepository.getTotalIncome(startDate, endDate)
        val totalExpenses = transactionRepository.getTotalExpenses(startDate, endDate)
        val netSavings = totalIncome - totalExpenses
        
        // Get category breakdown
        val categorySpending = getCategorySpending(startDate, endDate)
        
        // Get weekly comparison
        val weeklyComparison = getWeeklyComparison()
        
        // Get monthly trend
        val monthlyTrend = getMonthlyTrend()
        
        // Get transaction patterns
        val transactionPatterns = getTransactionPatterns(transactionList)
        
        return InsightsData(
            period = period,
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            netSavings = netSavings,
            highestSpendingCategory = categorySpending.maxByOrNull { it.amount },
            categoryBreakdown = categorySpending.sortedByDescending { it.amount }.take(5),
            weeklyComparison = weeklyComparison,
            monthlyTrend = monthlyTrend,
            transactionPatterns = transactionPatterns,
            averageDailySpending = if (totalExpenses > BigDecimal.ZERO) {
                totalExpenses.divide(BigDecimal(getDaysInPeriod(startDate, endDate)), java.math.MathContext.DECIMAL64)
            } else BigDecimal.ZERO
        )
    }

    private suspend fun getCategorySpending(startDate: Date, endDate: Date): List<CategorySpending> {
        val categoryList = categoryRepository.getExpenseCategories().first()

        return categoryList.mapNotNull { category ->
            val spending = transactionRepository.getTotalByCategory(category.id, startDate, endDate)
            if (spending > BigDecimal.ZERO) {
                CategorySpending(
                    name = category.name,
                    amount = spending,
                    percentage = 0f, // Will be calculated
                    color = androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(category.color))
                )
            } else null
        }
    }

    private suspend fun getWeeklyComparison(): WeeklyComparison {
        val calendar = Calendar.getInstance()
        val now = calendar.time
        
        // This week
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        val thisWeekStart = calendar.time
        
        calendar.time = now
        val thisWeekExpenses = transactionRepository.getTotalExpenses(thisWeekStart, now)
        
        // Last week
        calendar.add(Calendar.WEEK_OF_YEAR, -1)
        val lastWeekStart = calendar.time
        
        calendar.add(Calendar.DAY_OF_WEEK, 6) // Go to Sunday
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        val lastWeekEnd = calendar.time
        
        val lastWeekExpenses = transactionRepository.getTotalExpenses(lastWeekStart, lastWeekEnd)
        
        val changePercent = if (lastWeekExpenses > BigDecimal.ZERO) {
            ((thisWeekExpenses.toFloat() - lastWeekExpenses.toFloat()) / lastWeekExpenses.toFloat()) * 100
        } else 0f
        
        return WeeklyComparison(
            thisWeekExpenses = thisWeekExpenses,
            lastWeekExpenses = lastWeekExpenses,
            changePercentage = changePercent
        )
    }

    private suspend fun getMonthlyTrend(): List<MonthlyDataPoint> {
        val trend = mutableListOf<MonthlyDataPoint>()
        val calendar = Calendar.getInstance()
        
        // Get last 6 months
        for (i in 5 downTo 0) {
            calendar.time = Date()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.add(Calendar.MONTH, -i)
            val monthStart = calendar.time
            
            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
            val monthEnd = calendar.time
            
            val expenses = transactionRepository.getTotalExpenses(monthStart, monthEnd)
            val income = transactionRepository.getTotalIncome(monthStart, monthEnd)
            
            trend.add(
                MonthlyDataPoint(
                    month = java.text.SimpleDateFormat("MMM", Locale.getDefault()).format(monthStart),
                    income = income,
                    expenses = expenses,
                    savings = income - expenses
                )
            )
        }
        
        return trend.reversed()
    }

    private fun getTransactionPatterns(transactions: List<Transaction>): TransactionPatterns {
        val incomeTransactions = transactions.filter { it.type == TransactionType.INCOME }
        val expenseTransactions = transactions.filter { it.type == TransactionType.EXPENSE }
        
        // Most frequent income category
        val incomeCategoryPattern = incomeTransactions
            .groupBy { it.categoryId }
            .maxByOrNull { it.value.size }
            ?.let { (categoryId, txList) ->
                TransactionPattern(
                    type = "Most Common Income",
                    description = "${txList.size} transactions",
                    value = "Category ID $categoryId"
                )
            }
        
        // Most frequent expense category
        val expenseCategoryPattern = expenseTransactions
            .groupBy { it.categoryId }
            .maxByOrNull { it.value.size }
            ?.let { (categoryId, txList) ->
                TransactionPattern(
                    type = "Most Common Expense",
                    description = "${txList.size} transactions",
                    value = "Category ID $categoryId"
                )
            }
        
        // Average transaction amount
        val avgExpense = expenseTransactions
            .map { it.amount }
            .takeIf { it.isNotEmpty() }
            ?.fold(BigDecimal.ZERO, BigDecimal::add)
            ?.divide(
                BigDecimal.valueOf(expenseTransactions.size.toLong()),
                2,
                java.math.RoundingMode.HALF_UP
            )
        
        // Largest expense
        val largestExpense = expenseTransactions
            .maxByOrNull { it.amount }
        
        return TransactionPatterns(
            mostFrequentIncomeCategory = incomeCategoryPattern,
            mostFrequentExpenseCategory = expenseCategoryPattern,
            averageExpenseAmount = avgExpense ?: BigDecimal.ZERO,
            largestExpense = largestExpense
        )
    }

    private fun getDateRangeForPeriod(period: InsightPeriod): Pair<Date, Date> {
        val calendar = Calendar.getInstance()
        val endDate = calendar.time
        
        when (period) {
            InsightPeriod.THIS_WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
            }
            InsightPeriod.LAST_WEEK -> {
                calendar.add(Calendar.WEEK_OF_YEAR, -1)
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
            }
            InsightPeriod.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
            }
            InsightPeriod.LAST_MONTH -> {
                calendar.add(Calendar.MONTH, -1)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
            }
            InsightPeriod.THIS_YEAR -> {
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
            }
        }
        
        return Pair(calendar.time, endDate)
    }

    private fun getDaysInPeriod(startDate: Date, endDate: Date): Int {
        val diff = endDate.time - startDate.time
        return (diff / (1000 * 60 * 60 * 24)).toInt() + 1
    }
}

data class InsightsData(
    val period: InsightPeriod,
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val netSavings: BigDecimal,
    val highestSpendingCategory: CategorySpending?,
    val categoryBreakdown: List<CategorySpending>,
    val weeklyComparison: WeeklyComparison,
    val monthlyTrend: List<MonthlyDataPoint>,
    val transactionPatterns: TransactionPatterns,
    val averageDailySpending: BigDecimal
)

data class CategorySpending(
    val name: String,
    val amount: BigDecimal,
    val percentage: Float,
    val color: androidx.compose.ui.graphics.Color
)

data class WeeklyComparison(
    val thisWeekExpenses: BigDecimal,
    val lastWeekExpenses: BigDecimal,
    val changePercentage: Float
)

data class MonthlyDataPoint(
    val month: String,
    val income: BigDecimal,
    val expenses: BigDecimal,
    val savings: BigDecimal
)

data class TransactionPatterns(
    val mostFrequentIncomeCategory: TransactionPattern?,
    val mostFrequentExpenseCategory: TransactionPattern?,
    val averageExpenseAmount: BigDecimal,
    val largestExpense: Transaction?
)

data class TransactionPattern(
    val type: String,
    val description: String,
    val value: String
)

enum class InsightPeriod {
    THIS_WEEK, LAST_WEEK, THIS_MONTH, LAST_MONTH, THIS_YEAR
}
