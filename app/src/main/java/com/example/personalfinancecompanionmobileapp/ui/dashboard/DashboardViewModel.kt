package com.example.personalfinancecompanionmobileapp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.data.database.Transaction
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import com.example.personalfinancecompanionmobileapp.data.repository.TransactionRepository
import com.example.personalfinancecompanionmobileapp.data.repository.CategoryRepository
import com.example.personalfinancecompanionmobileapp.ui.components.ChartData
import com.example.personalfinancecompanionmobileapp.ui.components.CategorySpending
import com.example.personalfinancecompanionmobileapp.ui.components.InsightType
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
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _weeklyData = MutableStateFlow<List<ChartData>>(emptyList())
    val weeklyData: StateFlow<List<ChartData>> = _weeklyData.asStateFlow()

    private val _categoryBreakdown = MutableStateFlow<List<CategorySpending>>(emptyList())
    val categoryBreakdown: StateFlow<List<CategorySpending>> = _categoryBreakdown.asStateFlow()

    private val _insights = MutableStateFlow<List<FinancialInsight>>(emptyList())
    val insights: StateFlow<List<FinancialInsight>> = _insights.asStateFlow()

    private val _savingsGoal = MutableStateFlow(BigDecimal.ZERO)
    val savingsGoal: StateFlow<BigDecimal> = _savingsGoal.asStateFlow()

    init {
        loadDashboardData()
    }

    /** Call when transactions change so charts and insights stay current. */
    fun refreshDashboard() {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            loadWeeklySpending()
            loadCategoryBreakdown()
            generateInsights()
        }
    }

    private suspend fun loadWeeklySpending() {
        val calendar = Calendar.getInstance()
        val weeklyData = mutableListOf<ChartData>()
        
        // Get data for the last 7 days
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startDate = calendar.time.clone() as Date
            
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val endDate = calendar.time
            
            val dayTotal = transactionRepository.getTotalExpenses(startDate, endDate)
            val dayName = java.text.SimpleDateFormat("EEE", Locale.getDefault()).format(startDate)
            
            weeklyData.add(
                ChartData(
                    label = dayName,
                    value = dayTotal,
                    color = when (i) {
                        0 -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Today
                        1 -> androidx.compose.ui.graphics.Color(0xFF2196F3) // Yesterday
                        else -> androidx.compose.ui.graphics.Color(0xFF9E9E9E) // Other days
                    }
                )
            )
        }
        
        _weeklyData.value = weeklyData
    }

    private suspend fun loadCategoryBreakdown() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.time
        
        val monthEnd = Calendar.getInstance().time
        
        val categories = categoryRepository.getExpenseCategories().first()
        val categorySpending = mutableListOf<CategorySpending>()
        var totalSpending = BigDecimal.ZERO

        categories.forEach { category ->
            val spending = transactionRepository.getTotalByCategory(category.id, monthStart, monthEnd)
            totalSpending += spending
            categorySpending.add(
                CategorySpending(
                    name = category.name,
                    amount = spending,
                    percentage = 0f,
                    color = androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(category.color))
                )
            )
        }

        val breakdown = categorySpending.map { spending ->
            spending.copy(
                percentage = if (totalSpending > BigDecimal.ZERO) {
                    (spending.amount.toFloat() / totalSpending.toFloat()) * 100
                } else 0f
            )
        }.sortedByDescending { it.amount }

        _categoryBreakdown.value = breakdown.take(5)
    }

    private suspend fun generateInsights() {
        val calendar = Calendar.getInstance()
        val now = Date()
        
        // This month's data
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.time
        
        val monthlyIncome = transactionRepository.getTotalIncome(monthStart, now)
        val monthlyExpenses = transactionRepository.getTotalExpenses(monthStart, now)
        val monthlySavings = monthlyIncome - monthlyExpenses
        
        // Last month's data for comparison
        calendar.add(Calendar.MONTH, -1)
        val lastMonthStart = calendar.time
        calendar.add(Calendar.MONTH, 1)
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        val lastMonthEnd = calendar.time
        
        val lastMonthExpenses = transactionRepository.getTotalExpenses(lastMonthStart, lastMonthEnd)
        
        val insightsList = mutableListOf<FinancialInsight>()
        
        // Savings rate insight
        if (monthlyIncome > BigDecimal.ZERO) {
            val savingsRate = (monthlySavings.toFloat() / monthlyIncome.toFloat()) * 100
            insightsList.add(
                FinancialInsight(
                    title = "Savings Rate",
                    message = "You're saving ${String.format("%.1f", savingsRate)}% of your income this month",
                    type = if (savingsRate >= 20) InsightType.POSITIVE else if (savingsRate >= 10) InsightType.NEUTRAL else InsightType.WARNING
                )
            )
        }
        
        // Spending trend insight
        if (lastMonthExpenses > BigDecimal.ZERO) {
            val spendingChange = ((monthlyExpenses.toFloat() - lastMonthExpenses.toFloat()) / lastMonthExpenses.toFloat()) * 100
            val trendMessage = when {
                spendingChange > 5 -> "Your spending increased by ${String.format("%.1f", spendingChange)}% compared to last month"
                spendingChange < -5 -> "Great! Your spending decreased by ${String.format("%.1f", kotlin.math.abs(spendingChange))}% compared to last month"
                else -> "Your spending is relatively stable compared to last month"
            }
            
            insightsList.add(
                FinancialInsight(
                    title = "Spending Trend",
                    message = trendMessage,
                    type = if (spendingChange < 0) InsightType.POSITIVE else if (spendingChange > 10) InsightType.WARNING else InsightType.NEUTRAL
                )
            )
        }
        
        // Daily average insight
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val dailyAverage = monthlyExpenses.divide(BigDecimal(daysInMonth), java.math.MathContext.DECIMAL64)
        insightsList.add(
            FinancialInsight(
                title = "Daily Average",
                message = "You're spending an average of ${formatCurrency(dailyAverage)} per day this month",
                type = InsightType.NEUTRAL
            )
        )
        
        _insights.value = insightsList
    }

    fun setSavingsGoal(goal: BigDecimal) {
        _savingsGoal.value = goal
    }
}

data class FinancialInsight(
    val title: String,
    val message: String,
    val type: InsightType
)

private fun formatCurrency(amount: BigDecimal): String {
    val formatter = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US)
    return formatter.format(amount)
}
