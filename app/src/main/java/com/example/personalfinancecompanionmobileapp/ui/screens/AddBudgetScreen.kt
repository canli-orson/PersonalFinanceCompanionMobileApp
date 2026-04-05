package com.example.personalfinancecompanionmobileapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.personalfinancecompanionmobileapp.data.database.BudgetPeriod
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import com.example.personalfinancecompanionmobileapp.ui.budget.BudgetViewModel
import com.example.personalfinancecompanionmobileapp.ui.category.CategoryViewModel
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBudgetScreen(
    navController: NavController,
    budgetViewModel: BudgetViewModel = hiltViewModel(),
    categoryViewModel: CategoryViewModel = hiltViewModel()
) {
    val expenseCategories by categoryViewModel.expenseCategories.collectAsState()

    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedPeriod by remember { mutableStateOf(BudgetPeriod.MONTHLY) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showPeriodDialog by remember { mutableStateOf(false) }

    val isFormValid = name.isNotBlank() && 
                     amount.isNotBlank() && 
                     selectedCategoryId != null &&
                     amount.toBigDecimalOrNull() != null &&
                     amount.toBigDecimalOrNull()!! > BigDecimal.ZERO

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Budget") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Budget Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Budget Name") },
                placeholder = { Text("Enter budget name") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                }
            )

            // Category Selection
            Card(
                onClick = { showCategoryDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val categoryName = expenseCategories.find { it.id == selectedCategoryId }?.name 
                            ?: "Select category"
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select category")
                }
            }

            // Budget Amount
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Budget Amount") },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.AttachMoney, contentDescription = null)
                }
            )

            // Budget Period Selection
            Card(
                onClick = { showPeriodDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Budget Period",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = selectedPeriod.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select period")
                }
            }

            // Budget Information Card
            if (isFormValid) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Budget Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• ${selectedPeriod.name.lowercase().replaceFirstChar { it.uppercase() }} budget for ${expenseCategories.find { it.id == selectedCategoryId }?.name}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "• Amount: ${formatCurrency(BigDecimal(amount))}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "• Budget will reset automatically each ${selectedPeriod.name.lowercase()}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Create Button
            Button(
                onClick = {
                    if (isFormValid) {
                        budgetViewModel.addBudget(
                            name = name,
                            categoryId = selectedCategoryId!!,
                            amount = BigDecimal(amount),
                            period = selectedPeriod
                        )
                        navController.navigateUp()
                    }
                },
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Budget")
            }
        }
    }

    // Category Dialog
    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Select Category") },
            text = {
                if (expenseCategories.isEmpty()) {
                    Text(
                        text = "No expense categories available. Please create an expense category first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column {
                        expenseCategories.forEach { category ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedCategoryId == category.id,
                                    onClick = {
                                        selectedCategoryId = category.id
                                        showCategoryDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Period Dialog
    if (showPeriodDialog) {
        AlertDialog(
            onDismissRequest = { showPeriodDialog = false },
            title = { Text("Select Budget Period") },
            text = {
                Column {
                    BudgetPeriod.values().forEach { period ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPeriod == period,
                                onClick = {
                                    selectedPeriod = period
                                    showPeriodDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = period.name.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = when (period) {
                                        BudgetPeriod.WEEKLY -> "Resets every week"
                                        BudgetPeriod.MONTHLY -> "Resets every month"
                                        BudgetPeriod.YEARLY -> "Resets every year"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPeriodDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun formatCurrency(amount: BigDecimal): String {
    val formatter = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US)
    return formatter.format(amount)
}
