package com.example.personalfinancecompanionmobileapp.data.api

import com.example.personalfinancecompanionmobileapp.data.database.*
import kotlinx.coroutines.delay
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SimulatedApiService @Inject constructor() {
    
    // Simulate network delays
    private suspend fun simulateNetworkDelay() {
        delay((500 + (100..1000).random()).toLong()) // Random delay between 500-1500ms
    }
    
    // Simulate occasional network errors (10% chance)
    private suspend fun simulateNetworkError(): Boolean {
        return (1..10).random() == 1
    }
    
    // Transaction API endpoints
    suspend fun getTransactions(): ApiResult<List<Transaction>> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to fetch transactions")
        } else {
            ApiResult.Success(generateMockTransactions())
        }
    }
    
    suspend fun createTransaction(transaction: Transaction): ApiResult<Transaction> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to create transaction")
        } else {
            val newTransaction = transaction.copy(id = (1..1000).random().toLong())
            ApiResult.Success(newTransaction)
        }
    }
    
    suspend fun updateTransaction(transaction: Transaction): ApiResult<Transaction> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to update transaction")
        } else {
            ApiResult.Success(transaction)
        }
    }
    
    suspend fun deleteTransaction(transactionId: Long): ApiResult<Unit> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to delete transaction")
        } else {
            ApiResult.Success(Unit)
        }
    }
    
    // Category API endpoints
    suspend fun getCategories(): ApiResult<List<Category>> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to fetch categories")
        } else {
            ApiResult.Success(getDefaultCategories())
        }
    }
    
    // Budget API endpoints
    suspend fun getBudgets(): ApiResult<List<Budget>> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to fetch budgets")
        } else {
            ApiResult.Success(generateMockBudgets())
        }
    }
    
    suspend fun createBudget(budget: Budget): ApiResult<Budget> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to create budget")
        } else {
            val newBudget = budget.copy(id = (1..1000).random().toLong())
            ApiResult.Success(newBudget)
        }
    }
    
    // Savings Challenge API endpoints
    suspend fun getSavingsChallenges(): ApiResult<List<SavingsChallenge>> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to fetch savings challenges")
        } else {
            ApiResult.Success(generateMockSavingsChallenges())
        }
    }
    
    suspend fun createSavingsChallenge(challenge: SavingsChallenge): ApiResult<SavingsChallenge> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to create savings challenge")
        } else {
            val newChallenge = challenge.copy(id = (1..1000).random().toLong())
            ApiResult.Success(newChallenge)
        }
    }
    
    // Analytics API endpoints
    suspend fun getFinancialAnalytics(period: String): ApiResult<FinancialAnalytics> {
        simulateNetworkDelay()
        return if (simulateNetworkError()) {
            ApiResult.Error("Network error: Failed to fetch analytics")
        } else {
            ApiResult.Success(generateMockAnalytics(period))
        }
    }
    
    // Mock data generators
    private fun generateMockTransactions(): List<Transaction> {
        val transactions = mutableListOf<Transaction>()
        val calendar = Calendar.getInstance()
        
        for (i in 0..49) { // Generate 50 mock transactions
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            val date = calendar.time
            
            val isIncome = i % 5 == 0 // 20% income
            val amount = BigDecimal(
                when {
                    isIncome -> (1000..5000).random()
                    i % 3 == 0 -> (50..200).random() // Larger expenses
                    else -> (5..50).random() // Small expenses
                }
            )
            
            transactions.add(
                Transaction(
                    id = (i + 1).toLong(),
                    amount = amount,
                    description = when {
                        isIncome -> listOf("Salary", "Freelance", "Investment", "Gift").random()
                        i % 3 == 0 -> listOf("Groceries", "Rent", "Car Payment", "Utilities").random()
                        else -> listOf("Coffee", "Lunch", "Gas", "Entertainment").random()
                    },
                    categoryId = (1..10).random().toLong(),
                    date = date,
                    type = if (isIncome) TransactionType.INCOME else TransactionType.EXPENSE,
                    note = if (i % 7 == 0) "Mock transaction note" else null
                )
            )
        }
        
        return transactions
    }
    
    private fun getDefaultCategories(): List<Category> {
        return listOf(
            // Income categories
            Category(1, "Salary", "💰", "#4CAF50", isDefault = true, type = TransactionType.INCOME),
            Category(2, "Freelance", "💼", "#2196F3", isDefault = true, type = TransactionType.INCOME),
            Category(3, "Investment", "📈", "#9C27B0", isDefault = true, type = TransactionType.INCOME),
            Category(4, "Gift", "🎁", "#FF9800", isDefault = true, type = TransactionType.INCOME),
            Category(5, "Other Income", "💵", "#607D8B", isDefault = true, type = TransactionType.INCOME),
            
            // Expense categories
            Category(6, "Food", "🍔", "#F44336", isDefault = true, type = TransactionType.EXPENSE),
            Category(7, "Transport", "🚗", "#3F51B5", isDefault = true, type = TransactionType.EXPENSE),
            Category(8, "Shopping", "🛍️", "#E91E63", isDefault = true, type = TransactionType.EXPENSE),
            Category(9, "Entertainment", "🎬", "#9C27B0", isDefault = true, type = TransactionType.EXPENSE),
            Category(10, "Bills", "📄", "#FF5722", isDefault = true, type = TransactionType.EXPENSE),
            Category(11, "Health", "🏥", "#4CAF50", isDefault = true, type = TransactionType.EXPENSE),
            Category(12, "Education", "📚", "#2196F3", isDefault = true, type = TransactionType.EXPENSE),
            Category(13, "Travel", "✈️", "#FF9800", isDefault = true, type = TransactionType.EXPENSE),
            Category(14, "Other", "📝", "#607D8B", isDefault = true, type = TransactionType.EXPENSE)
        )
    }
    
    private fun generateMockBudgets(): List<Budget> {
        val budgets = mutableListOf<Budget>()
        val calendar = Calendar.getInstance()
        
        getDefaultCategories().filter { it.type == TransactionType.EXPENSE }.forEach { category ->
            budgets.add(
                Budget(
                    id = (1..1000).random().toLong(),
                    name = "${category.name} Budget",
                    categoryId = category.id,
                    amount = BigDecimal(
                        when (category.name) {
                            "Food" -> (300..600).random()
                            "Transport" -> (100..300).random()
                            "Shopping" -> (200..500).random()
                            "Entertainment" -> (50..200).random()
                            "Bills" -> (500..1500).random()
                            else -> (100..400).random()
                        }
                    ),
                    spent = BigDecimal((0..300).random()),
                    period = BudgetPeriod.MONTHLY,
                    startDate = calendar.apply { set(Calendar.DAY_OF_MONTH, 1) }.time,
                    endDate = calendar.apply { 
                        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                    }.time,
                    isActive = true
                )
            )
        }
        
        return budgets
    }
    
    private fun generateMockSavingsChallenges(): List<SavingsChallenge> {
        val challenges = mutableListOf<SavingsChallenge>()
        val calendar = Calendar.getInstance()
        
        challenges.add(
            SavingsChallenge(
                id = 1,
                title = "Monthly Savings Challenge",
                description = "Save $500 this month",
                targetAmount = BigDecimal(500),
                currentAmount = BigDecimal(250),
                startDate = calendar.apply { set(Calendar.DAY_OF_MONTH, 1) }.time,
                endDate = calendar.apply { 
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                }.time,
                challengeType = ChallengeType.MONTHLY_SAVINGS,
                isActive = true,
                isCompleted = false,
                streakDays = 15,
                difficulty = ChallengeDifficulty.MEDIUM
            )
        )
        
        challenges.add(
            SavingsChallenge(
                id = 2,
                title = "No-Spend Weekend",
                description = "Don't spend any money this weekend",
                targetAmount = BigDecimal.ZERO,
                currentAmount = BigDecimal.ZERO,
                startDate = calendar.apply { 
                    set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
                }.time,
                endDate = calendar.apply { 
                    set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
                }.time,
                challengeType = ChallengeType.NO_SPEND_DAYS,
                isActive = true,
                isCompleted = false,
                streakDays = 1,
                difficulty = ChallengeDifficulty.HARD
            )
        )
        
        return challenges
    }
    
    private fun generateMockAnalytics(period: String): FinancialAnalytics {
        return FinancialAnalytics(
            totalIncome = BigDecimal((3000..8000).random()),
            totalExpenses = BigDecimal((2000..6000).random()),
            netSavings = BigDecimal((-1000..3000).random()),
            averageDailySpending = BigDecimal((50..200).random()),
            topSpendingCategory = "Food",
            weeklyComparison = WeeklyComparisonData(
                thisWeek = BigDecimal((100..500).random()),
                lastWeek = BigDecimal((100..500).random()),
                changePercentage = (-20..20).random().toFloat()
            ),
            monthlyTrend = (1..6).map {
                MonthlyTrendData(
                    month = java.text.SimpleDateFormat("MMM", Locale.getDefault()).format(
                        Calendar.getInstance().apply { add(Calendar.MONTH, -it) }.time
                    ),
                    income = BigDecimal((2000..8000).random()),
                    expenses = BigDecimal((1500..6000).random())
                )
            }.reversed()
        )
    }
}

// API Result wrapper
sealed class ApiResult<T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error<T>(val message: String) : ApiResult<T>()
    data class Loading<T>(val message: String = "Loading...") : ApiResult<T>()
}

// Data models for API responses
data class FinancialAnalytics(
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val netSavings: BigDecimal,
    val averageDailySpending: BigDecimal,
    val topSpendingCategory: String,
    val weeklyComparison: WeeklyComparisonData,
    val monthlyTrend: List<MonthlyTrendData>
)

data class WeeklyComparisonData(
    val thisWeek: BigDecimal,
    val lastWeek: BigDecimal,
    val changePercentage: Float
)

data class MonthlyTrendData(
    val month: String,
    val income: BigDecimal,
    val expenses: BigDecimal
)
