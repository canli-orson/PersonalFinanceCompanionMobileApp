package com.example.personalfinancecompanionmobileapp.data.repository

import com.example.personalfinancecompanionmobileapp.data.api.ApiResult
import com.example.personalfinancecompanionmobileapp.data.api.SimulatedApiService
import com.example.personalfinancecompanionmobileapp.data.api.FinancialAnalytics as ApiFinancialAnalytics
import com.example.personalfinancecompanionmobileapp.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnifiedDataRepository @Inject constructor(
    private val apiService: SimulatedApiService,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val budgetDao: BudgetDao,
    private val savingsChallengeDao: SavingsChallengeDao
) {
    
    // Transaction operations with API-first approach
    fun getTransactions(): Flow<ApiResult<List<Transaction>>> = flow {
        emit(ApiResult.Loading("Fetching transactions..."))
        
        try {
            // Try API first
            when (val apiResult = apiService.getTransactions()) {
                is ApiResult.Success -> {
                    // Update local cache with fresh data
                    transactionDao.deleteAllTransactions()
                    apiResult.data.forEach { transactionDao.insertTransaction(it) }
                    emit(ApiResult.Success(apiResult.data))
                }
                is ApiResult.Error -> {
                    // Fallback to local cache
                    emit(ApiResult.Loading("Using cached data..."))
                    val localTransactions = transactionDao.getAllTransactions()
                    localTransactions.collect { transactions ->
                        emit(ApiResult.Success(transactions))
                    }
                }
                is ApiResult.Loading -> {
                    emit(apiResult)
                }
            }
        } catch (e: Exception) {
            // Fallback to local cache on any error
            emit(ApiResult.Loading("Using cached data..."))
            val localTransactions = transactionDao.getAllTransactions()
            localTransactions.collect { transactions ->
                emit(ApiResult.Success(transactions))
            }
        }
    }
    
    suspend fun createTransaction(transaction: Transaction): ApiResult<Transaction> {
        return try {
            when (val apiResult = apiService.createTransaction(transaction)) {
                is ApiResult.Success -> {
                    // Update local cache
                    transactionDao.insertTransaction(apiResult.data)
                    ApiResult.Success(apiResult.data)
                }
                is ApiResult.Error -> {
                    // Try to create locally as fallback
                    val localId = transactionDao.insertTransaction(transaction)
                    val localTransaction = transaction.copy(id = localId)
                    ApiResult.Success(localTransaction)
                }
                is ApiResult.Loading -> apiResult
            }
        } catch (e: Exception) {
            // Fallback to local creation
            val localId = transactionDao.insertTransaction(transaction)
            val localTransaction = transaction.copy(id = localId)
            ApiResult.Success(localTransaction)
        }
    }
    
    suspend fun updateTransaction(transaction: Transaction): ApiResult<Transaction> {
        return try {
            when (val apiResult = apiService.updateTransaction(transaction)) {
                is ApiResult.Success -> {
                    // Update local cache
                    transactionDao.updateTransaction(transaction)
                    ApiResult.Success(apiResult.data)
                }
                is ApiResult.Error -> {
                    // Update locally as fallback
                    transactionDao.updateTransaction(transaction)
                    ApiResult.Success(transaction)
                }
                is ApiResult.Loading -> apiResult
            }
        } catch (e: Exception) {
            // Fallback to local update
            transactionDao.updateTransaction(transaction)
            ApiResult.Success(transaction)
        }
    }
    
    suspend fun deleteTransaction(transactionId: Long): ApiResult<Unit> {
        return try {
            when (val apiResult = apiService.deleteTransaction(transactionId)) {
                is ApiResult.Success -> {
                    // Update local cache
                    transactionDao.deleteTransactionById(transactionId)
                    ApiResult.Success(Unit)
                }
                is ApiResult.Error -> {
                    // Delete locally as fallback
                    transactionDao.deleteTransactionById(transactionId)
                    ApiResult.Success(Unit)
                }
                is ApiResult.Loading -> apiResult
            }
        } catch (e: Exception) {
            // Fallback to local deletion
            transactionDao.deleteTransactionById(transactionId)
            ApiResult.Success(Unit)
        }
    }
    
    // Category operations
    fun getCategories(): Flow<ApiResult<List<Category>>> = flow {
        emit(ApiResult.Loading("Fetching categories..."))
        
        try {
            when (val apiResult = apiService.getCategories()) {
                is ApiResult.Success -> {
                    // Update local cache
                    categoryDao.deleteAllCategories()
                    apiResult.data.forEach { categoryDao.insertCategory(it) }
                    emit(ApiResult.Success(apiResult.data))
                }
                is ApiResult.Error -> {
                    // Fallback to local cache
                    emit(ApiResult.Loading("Using cached categories..."))
                    val localCategories = categoryDao.getAllCategories()
                    localCategories.collect { categories ->
                        emit(ApiResult.Success(categories))
                    }
                }
                is ApiResult.Loading -> emit(apiResult)
            }
        } catch (e: Exception) {
            // Fallback to local cache
            emit(ApiResult.Loading("Using cached categories..."))
            val localCategories = categoryDao.getAllCategories()
            localCategories.collect { categories ->
                emit(ApiResult.Success(categories))
            }
        }
    }
    
    // Budget operations
    fun getBudgets(): Flow<ApiResult<List<Budget>>> = flow {
        emit(ApiResult.Loading("Fetching budgets..."))
        
        try {
            when (val apiResult = apiService.getBudgets()) {
                is ApiResult.Success -> {
                    // Update local cache
                    budgetDao.deleteAllBudgets()
                    apiResult.data.forEach { budgetDao.insertBudget(it) }
                    emit(ApiResult.Success(apiResult.data))
                }
                is ApiResult.Error -> {
                    // Fallback to local cache
                    emit(ApiResult.Loading("Using cached budgets..."))
                    val localBudgets = budgetDao.getAllBudgets()
                    localBudgets.collect { budgets ->
                        emit(ApiResult.Success(budgets))
                    }
                }
                is ApiResult.Loading -> emit(apiResult)
            }
        } catch (e: Exception) {
            // Fallback to local cache
            emit(ApiResult.Loading("Using cached budgets..."))
            val localBudgets = budgetDao.getAllBudgets()
            localBudgets.collect { budgets ->
                emit(ApiResult.Success(budgets))
            }
        }
    }
    
    suspend fun createBudget(budget: Budget): ApiResult<Budget> {
        return try {
            when (val apiResult = apiService.createBudget(budget)) {
                is ApiResult.Success -> {
                    // Update local cache
                    budgetDao.insertBudget(apiResult.data)
                    ApiResult.Success(apiResult.data)
                }
                is ApiResult.Error -> {
                    // Create locally as fallback
                    val localId = budgetDao.insertBudget(budget)
                    val localBudget = budget.copy(id = localId)
                    ApiResult.Success(localBudget)
                }
                is ApiResult.Loading -> apiResult
            }
        } catch (e: Exception) {
            // Fallback to local creation
            val localId = budgetDao.insertBudget(budget)
            val localBudget = budget.copy(id = localId)
            ApiResult.Success(localBudget)
        }
    }
    
    // Savings Challenge operations
    fun getSavingsChallenges(): Flow<ApiResult<List<SavingsChallenge>>> = flow {
        emit(ApiResult.Loading("Fetching savings challenges..."))
        
        try {
            when (val apiResult = apiService.getSavingsChallenges()) {
                is ApiResult.Success -> {
                    // Update local cache
                    savingsChallengeDao.deleteAllChallenges()
                    apiResult.data.forEach { savingsChallengeDao.insertChallenge(it) }
                    emit(ApiResult.Success(apiResult.data))
                }
                is ApiResult.Error -> {
                    // Fallback to local cache
                    emit(ApiResult.Loading("Using cached challenges..."))
                    val localChallenges = savingsChallengeDao.getActiveChallenges()
                    localChallenges.collect { challenges ->
                        emit(ApiResult.Success(challenges))
                    }
                }
                is ApiResult.Loading -> emit(apiResult)
            }
        } catch (e: Exception) {
            // Fallback to local cache
            emit(ApiResult.Loading("Using cached challenges..."))
            val localChallenges = savingsChallengeDao.getActiveChallenges()
            localChallenges.collect { challenges ->
                emit(ApiResult.Success(challenges))
            }
        }
    }
    
    suspend fun createSavingsChallenge(challenge: SavingsChallenge): ApiResult<SavingsChallenge> {
        return try {
            when (val apiResult = apiService.createSavingsChallenge(challenge)) {
                is ApiResult.Success -> {
                    // Update local cache
                    savingsChallengeDao.insertChallenge(apiResult.data)
                    ApiResult.Success(apiResult.data)
                }
                is ApiResult.Error -> {
                    // Create locally as fallback
                    val localId = savingsChallengeDao.insertChallenge(challenge)
                    val localChallenge = challenge.copy(id = localId)
                    ApiResult.Success(localChallenge)
                }
                is ApiResult.Loading -> apiResult
            }
        } catch (e: Exception) {
            // Fallback to local creation
            val localId = savingsChallengeDao.insertChallenge(challenge)
            val localChallenge = challenge.copy(id = localId)
            ApiResult.Success(localChallenge)
        }
    }
    
    // Analytics operations
    suspend fun getFinancialAnalytics(period: String): ApiResult<FinancialAnalytics> {
        return try {
            when (val apiResult = apiService.getFinancialAnalytics(period)) {
                is ApiResult.Success -> {
                    // Convert API FinancialAnalytics to Database FinancialAnalytics
                    val apiAnalytics = apiResult.data
                    val dbAnalytics = FinancialAnalytics(
                        totalIncome = apiAnalytics.totalIncome,
                        totalExpenses = apiAnalytics.totalExpenses,
                        netIncome = apiAnalytics.netSavings,
                        savingsRate = if (apiAnalytics.totalIncome > BigDecimal.ZERO) {
                            (apiAnalytics.netSavings.divide(apiAnalytics.totalIncome, java.math.MathContext.DECIMAL64) * BigDecimal.valueOf(100)).toDouble()
                        } else 0.0,
                        topExpenseCategory = apiAnalytics.topSpendingCategory,
                        averageTransactionAmount = BigDecimal.ZERO, // Calculate from transactions if needed
                        transactionCount = 0 // Get from transactions if needed
                    )
                    ApiResult.Success(dbAnalytics)
                }
                is ApiResult.Error -> {
                    // Generate local analytics as fallback
                    val localAnalytics = generateLocalAnalytics(period)
                    ApiResult.Success(localAnalytics)
                }
                is ApiResult.Loading -> ApiResult.Loading("Loading analytics...")
            }
        } catch (e: Exception) {
            // Generate local analytics as fallback
            val localAnalytics = generateLocalAnalytics(period)
            ApiResult.Success(localAnalytics)
        }
    }
    
    // Convenience methods for specific queries
    fun getIncomeCategories(): Flow<List<Category>> {
        return categoryDao.getIncomeCategories()
    }
    
    fun getExpenseCategories(): Flow<List<Category>> {
        return categoryDao.getExpenseCategories()
    }
    
    suspend fun getTotalIncome(startDate: Date, endDate: Date): BigDecimal {
        return transactionDao.getTotalIncome(startDate, endDate)
    }
    
    suspend fun getTotalExpenses(startDate: Date, endDate: Date): BigDecimal {
        return transactionDao.getTotalExpenses(startDate, endDate)
    }
    
    suspend fun getTotalByCategory(categoryId: Long, startDate: Date, endDate: Date): BigDecimal {
        return transactionDao.getTotalByCategory(categoryId, startDate, endDate)
    }
    
    fun getTransactionsByDateRange(startDate: Date, endDate: Date): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByDateRange(startDate, endDate)
    }
    
    // Local analytics generation as fallback
    private suspend fun generateLocalAnalytics(period: String): FinancialAnalytics {
        val calendar = Calendar.getInstance()
        val (startDate, endDate) = when (period) {
            "this_week" -> {
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                val start = calendar.time
                calendar.time = Date()
                val end = calendar.time
                Pair(start, end)
            }
            "this_month" -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                val start = calendar.time
                calendar.time = Date()
                val end = calendar.time
                Pair(start, end)
            }
            else -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                val start = calendar.time
                calendar.time = Date()
                val end = calendar.time
                Pair(start, end)
            }
        }
        
        val totalIncome = getTotalIncome(startDate, endDate)
        val totalExpenses = getTotalExpenses(startDate, endDate)
        val netIncome = totalIncome - totalExpenses
        
        // Get category breakdown
        val expenseCategories = categoryDao.getExpenseCategories()
        var topSpendingCategory = "Unknown"
        var maxSpending = BigDecimal.ZERO
        
        expenseCategories.collect { categories ->
            categories.forEach { category ->
                val spending = getTotalByCategory(category.id, startDate, endDate)
                if (spending > maxSpending) {
                    maxSpending = spending
                    topSpendingCategory = category.name
                }
            }
        }
        
        val transactionCount = transactionDao.getTransactionCount(startDate, endDate)
        
        return FinancialAnalytics(
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            netIncome = netIncome,
            savingsRate = if (totalIncome > BigDecimal.ZERO) {
                (netIncome.divide(totalIncome, java.math.MathContext.DECIMAL64) * BigDecimal.valueOf(100)).toDouble()
            } else 0.0,
            topExpenseCategory = topSpendingCategory,
            averageTransactionAmount = if (transactionCount > 0) {
                totalExpenses.divide(BigDecimal(transactionCount), java.math.MathContext.DECIMAL64)
            } else BigDecimal.ZERO,
            transactionCount = transactionCount
        )
    }
}
