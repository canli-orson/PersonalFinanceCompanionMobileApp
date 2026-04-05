package com.example.personalfinancecompanionmobileapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.personalfinancecompanionmobileapp.data.database.Transaction
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import com.example.personalfinancecompanionmobileapp.ui.components.MobileAmountInput
import com.example.personalfinancecompanionmobileapp.ui.components.MobileCategorySelector
import com.example.personalfinancecompanionmobileapp.ui.components.MobileDateInput
import com.example.personalfinancecompanionmobileapp.ui.components.MobileDescriptionInput
import com.example.personalfinancecompanionmobileapp.ui.components.MobileNoteInput
import com.example.personalfinancecompanionmobileapp.ui.components.MobileFormActions
import com.example.personalfinancecompanionmobileapp.ui.components.MobileValidationSummary
import com.example.personalfinancecompanionmobileapp.ui.components.MobileTransactionTypeSelector
import com.example.personalfinancecompanionmobileapp.ui.components.MobileFormCard
import com.example.personalfinancecompanionmobileapp.ui.transaction.TransactionViewModel
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    navController: androidx.navigation.NavController,
    editingTransactionId: Long? = null,
    startAsIncome: Boolean = false,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    var loadedTransaction by remember { mutableStateOf<Transaction?>(null) }
    var isLoadingEdit by remember { mutableStateOf(false) }

    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())) }
    var note by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var transactionType by remember(editingTransactionId, startAsIncome) {
        mutableStateOf(
            when {
                editingTransactionId != null -> "Expense"
                startAsIncome -> "Income"
                else -> "Expense"
            }
        )
    }
    var showValidationErrors by remember { mutableStateOf(false) }

    val categoriesForType = categories.filter {
        (transactionType == "Income" && it.type == TransactionType.INCOME) ||
            (transactionType == "Expense" && it.type == TransactionType.EXPENSE)
    }
    val categoryNames = categoriesForType.map { it.name }

    LaunchedEffect(transactionType, categoryNames) {
        if (selectedCategory != null && selectedCategory !in categoryNames) {
            selectedCategory = null
        }
    }
    var didSeedForm by remember(editingTransactionId) { mutableStateOf(false) }

    LaunchedEffect(editingTransactionId) {
        didSeedForm = false
        if (editingTransactionId == null) {
            loadedTransaction = null
            isLoadingEdit = false
            return@LaunchedEffect
        }
        isLoadingEdit = true
        loadedTransaction = viewModel.getTransactionById(editingTransactionId)
        isLoadingEdit = false
    }

    LaunchedEffect(loadedTransaction?.id, categories, didSeedForm) {
        if (didSeedForm) return@LaunchedEffect
        val t = loadedTransaction ?: return@LaunchedEffect
        if (categories.isEmpty()) return@LaunchedEffect
        amount = t.amount.stripTrailingZeros().toPlainString()
        description = t.description
        val fmt = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        date = fmt.format(t.date)
        note = t.note.orEmpty()
        selectedCategory = categories.find { it.id == t.categoryId }?.name
        transactionType = if (t.type == TransactionType.INCOME) "Income" else "Expense"
        didSeedForm = true
    }
    
    fun isValidDate(dateStr: String): Boolean {
        return try {
            SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).parse(dateStr)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    fun validateForm(): List<String> {
        val errors = mutableListOf<String>()
        
        if (amount.isBlank()) {
            errors.add("Amount is required")
        } else {
            try {
                BigDecimal(amount)
            } catch (e: Exception) {
                errors.add("Invalid amount")
            }
        }
        
        if (description.isBlank()) {
            errors.add("Description is required")
        }
        
        if (!isValidDate(date)) {
            errors.add("Please enter a valid date (MM/DD/YYYY)")
        }
        
        if (selectedCategory == null) {
            errors.add("Category is required")
        }
        
        return errors
    }
    
    fun fadeIn(): EnterTransition {
        return fadeIn(
            animationSpec = tween(
                durationMillis = 300,
                easing = FastOutSlowInEasing
            )
        )
    }
    
    fun fadeOut(): ExitTransition {
        return fadeOut(
            animationSpec = tween(
                durationMillis = 300,
                easing = FastOutSlowInEasing
            )
        )
    }
    
    val formTitle = when {
        editingTransactionId != null -> "Edit entry"
        startAsIncome -> "Add earning"
        else -> "Add spending"
    }
    val formSubtitle = when {
        editingTransactionId != null -> "Update amount, category, or date."
        else -> "Amount → what it was → category → date. You can switch money in/out below."
    }

    MobileFormCard(
        title = formTitle,
        subtitle = formSubtitle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                editingTransactionId != null && isLoadingEdit -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                editingTransactionId != null && !isLoadingEdit && loadedTransaction == null -> {
                    Text(
                        text = "This transaction could not be found.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { navController.navigateUp() }) {
                        Text("Go back")
                    }
                }
                else -> {
            // Transaction Type Selector
            MobileTransactionTypeSelector(
                selectedType = transactionType,
                onTypeSelected = {
                    transactionType = it
                    showValidationErrors = false
                }
            )
            
            // Amount Input
            MobileAmountInput(
                value = amount,
                onValueChange = { amount = it },
                label = "Amount",
                error = if (showValidationErrors && amount.isBlank()) "Amount is required" else null
            )
            
            // Description Input
            MobileDescriptionInput(
                value = description,
                onValueChange = { description = it },
                label = "Description",
                error = if (showValidationErrors && description.isBlank()) "Description is required" else null
            )
            
            // Category Selector (only categories that match income vs expense)
            MobileCategorySelector(
                selectedCategory = selectedCategory,
                categories = categoryNames,
                onCategorySelected = { selectedCategory = it },
                label = "Category",
                error = if (showValidationErrors && selectedCategory == null) "Category is required" else null
            )
            
            // Date Input
            MobileDateInput(
                value = date,
                onValueChange = { date = it },
                label = "Date",
                error = if (showValidationErrors && !isValidDate(date)) "Please enter a valid date" else null
            )
            
            // Note Input (Optional)
            MobileNoteInput(
                value = note,
                onValueChange = { note = it },
                label = "Note (Optional)",
                maxLength = 200
            )
            
            // Validation Summary
            val errors = validateForm()
            AnimatedVisibility(
                visible = showValidationErrors && errors.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                MobileValidationSummary(
                    errors = errors
                )
            }
            
            // Form Actions
            MobileFormActions(
                onCancel = { navController.navigateUp() },
                submitText = if (editingTransactionId != null) "Update" else "Save",
                onSubmit = {
                    showValidationErrors = true
                    val validationErrors = validateForm()
                    if (validationErrors.isEmpty()) {
                        val parsedDate =
                            SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).parse(date) ?: Date()
                        val categoryId = categoriesForType.find { it.name == selectedCategory }?.id
                            ?: categories.find { it.name == selectedCategory }?.id
                            ?: 1L
                        val type = if (transactionType == "Income") {
                            TransactionType.INCOME
                        } else {
                            TransactionType.EXPENSE
                        }
                        val existing = loadedTransaction
                        if (editingTransactionId != null && existing != null) {
                            viewModel.updateTransaction(
                                existing.copy(
                                    amount = BigDecimal(amount),
                                    description = description,
                                    categoryId = categoryId,
                                    type = type,
                                    date = parsedDate,
                                    note = note.ifBlank { null }
                                )
                            )
                        } else {
                            viewModel.addTransaction(
                                amount = BigDecimal(amount),
                                description = description,
                                categoryId = categoryId,
                                type = type,
                                date = parsedDate,
                                note = note.ifBlank { null }
                            )
                        }
                        navController.navigateUp()
                    }
                }
            )
                }
            }
        }
    }
}
