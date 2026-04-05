package com.example.personalfinancecompanionmobileapp.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.data.database.Category
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import com.example.personalfinancecompanionmobileapp.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _incomeCategories = MutableStateFlow<List<Category>>(emptyList())
    val incomeCategories: StateFlow<List<Category>> = _incomeCategories.asStateFlow()

    private val _expenseCategories = MutableStateFlow<List<Category>>(emptyList())
    val expenseCategories: StateFlow<List<Category>> = _expenseCategories.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                categoryRepository.getAllCategories().collect { categoryList ->
                    _categories.value = categoryList
                    _incomeCategories.value =
                        categoryList.filter { it.type == TransactionType.INCOME }
                    _expenseCategories.value =
                        categoryList.filter { it.type == TransactionType.EXPENSE }
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    fun addCategory(
        name: String,
        icon: String,
        color: String,
        type: TransactionType,
        isDefault: Boolean = false
    ) {
        viewModelScope.launch {
            try {
                val category = Category(
                    name = name,
                    icon = icon,
                    color = color,
                    type = type,
                    isDefault = isDefault
                )
                categoryRepository.insertCategory(category)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            try {
                categoryRepository.updateCategory(category)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            try {
                categoryRepository.deleteCategory(category)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    suspend fun getCategoryById(id: Long): Category? {
        return try {
            categoryRepository.getCategoryById(id)
        } catch (e: Exception) {
            null
        }
    }
}
