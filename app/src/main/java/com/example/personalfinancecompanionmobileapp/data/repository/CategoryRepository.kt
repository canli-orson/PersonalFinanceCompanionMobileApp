package com.example.personalfinancecompanionmobileapp.data.repository

import com.example.personalfinancecompanionmobileapp.data.database.Category
import com.example.personalfinancecompanionmobileapp.data.database.CategoryDao
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import kotlinx.coroutines.flow.Flow
import javax.inject.Singleton

@Singleton
class CategoryRepository(
    private val categoryDao: CategoryDao
) {
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()

    fun getIncomeCategories(): Flow<List<Category>> = 
        categoryDao.getCategoriesByType(TransactionType.INCOME)

    fun getExpenseCategories(): Flow<List<Category>> = 
        categoryDao.getCategoriesByType(TransactionType.EXPENSE)

    suspend fun getCategoryById(id: Long): Category? = categoryDao.getCategoryById(id)

    suspend fun insertCategory(category: Category): Long = categoryDao.insertCategory(category)

    suspend fun updateCategory(category: Category) = categoryDao.updateCategory(category)

    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)

    suspend fun deleteCategoryById(id: Long) = categoryDao.deleteCategoryById(id)
}
