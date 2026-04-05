package com.example.personalfinancecompanionmobileapp.data.repository

import com.example.personalfinancecompanionmobileapp.data.database.Budget
import com.example.personalfinancecompanionmobileapp.data.database.BudgetDao
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Singleton

@Singleton
class BudgetRepository(
    private val budgetDao: BudgetDao
) {
    fun getAllActiveBudgets(): Flow<List<Budget>> = budgetDao.getAllActiveBudgets()

    fun getCurrentBudgets(): Flow<List<Budget>> = budgetDao.getCurrentBudgets()

    suspend fun getBudgetByCategory(categoryId: Long): Budget? = 
        budgetDao.getBudgetByCategory(categoryId)

    suspend fun getBudgetById(id: Long): Budget? = budgetDao.getBudgetById(id)

    suspend fun insertBudget(budget: Budget): Long = budgetDao.insertBudget(budget)

    suspend fun updateBudget(budget: Budget) = budgetDao.updateBudget(budget)

    suspend fun deleteBudget(budget: Budget) = budgetDao.deleteBudget(budget)

    suspend fun deleteBudgetById(id: Long) = budgetDao.deleteBudgetById(id)
}
