package com.example.personalfinancecompanionmobileapp.data.database

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseInitializer @Inject constructor(
    private val categoryDao: CategoryDao,
    private val budgetDao: BudgetDao,
    private val savingsChallengeDao: SavingsChallengeDao
) {
    fun initializeDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            // Check if categories already exist
            val categories = categoryDao.getAllCategories().first()
            if (categories.isEmpty()) {
                // Insert default income categories
                val incomeCategories = listOf(
                    Category(name = "Salary", icon = "💰", color = "#4CAF50", type = TransactionType.INCOME, isDefault = true),
                    Category(name = "Freelance", icon = "💼", color = "#2196F3", type = TransactionType.INCOME, isDefault = true),
                    Category(name = "Investment", icon = "📈", color = "#FF9800", type = TransactionType.INCOME, isDefault = true),
                    Category(name = "Gift", icon = "🎁", color = "#9C27B0", type = TransactionType.INCOME, isDefault = true),
                    Category(name = "Other Income", icon = "💵", color = "#607D8B", type = TransactionType.INCOME, isDefault = true)
                )
                
                // Insert default expense categories
                val expenseCategories = listOf(
                    Category(name = "Food & Dining", icon = "🍔", color = "#F44336", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Transportation", icon = "🚗", color = "#FF5722", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Shopping", icon = "🛍️", color = "#E91E63", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Entertainment", icon = "🎬", color = "#9C27B0", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Bills & Utilities", icon = "📱", color = "#3F51B5", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Healthcare", icon = "🏥", color = "#009688", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Education", icon = "📚", color = "#795548", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Travel", icon = "✈️", color = "#00BCD4", type = TransactionType.EXPENSE, isDefault = true),
                    Category(name = "Other Expense", icon = "📝", color = "#607D8B", type = TransactionType.EXPENSE, isDefault = true)
                )
                
                incomeCategories.forEach { categoryDao.insertCategory(it) }
                expenseCategories.forEach { categoryDao.insertCategory(it) }
            }
        }
    }
}
