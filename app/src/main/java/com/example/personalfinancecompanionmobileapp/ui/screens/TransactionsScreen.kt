package com.example.personalfinancecompanionmobileapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.personalfinancecompanionmobileapp.data.database.TransactionType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.personalfinancecompanionmobileapp.ui.components.EmptyStateScreen
import com.example.personalfinancecompanionmobileapp.ui.components.FloatingActionButtonWithMenu
import com.example.personalfinancecompanionmobileapp.ui.components.PersonalFinanceBottomNavigation
import com.example.personalfinancecompanionmobileapp.ui.transaction.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    navController: NavController,
    transactionViewModel: TransactionViewModel = hiltViewModel()
) {
    val transactions by transactionViewModel.transactions.collectAsState()
    val isLoading by transactionViewModel.isLoading.collectAsState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var typeFilterKey by rememberSaveable { mutableStateOf(TransactionListFilter.All.name) }
    val typeFilter = runCatching { TransactionListFilter.valueOf(typeFilterKey) }
        .getOrDefault(TransactionListFilter.All)

    val filteredTransactions = remember(transactions, searchQuery, typeFilter) {
        val q = searchQuery.trim().lowercase()
        transactions.filter { tx ->
            val matchesType = when (typeFilter) {
                TransactionListFilter.All -> true
                TransactionListFilter.Income -> tx.type == TransactionType.INCOME
                TransactionListFilter.Expense -> tx.type == TransactionType.EXPENSE
            }
            val matchesSearch = q.isEmpty() ||
                tx.description.lowercase().contains(q) ||
                (tx.note?.lowercase()?.contains(q) == true)
            matchesType && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transactions") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButtonWithMenu(
                onAddEarning = { navController.navigate("add_earning") },
                onAddSpending = { navController.navigate("add_transaction") },
                onAddBudget = { navController.navigate("add_budget") },
                onAddChallenge = { navController.navigate("challenges") }
            )
        },
        bottomBar = {
            PersonalFinanceBottomNavigation(
                currentRoute = "transactions",
                onNavigationSelected = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (transactions.isEmpty()) {
            EmptyStateScreen(
                title = "Nothing here yet",
                description = "Add money you received (earnings) or money you spent — same screen, clearer labels on the dashboard.",
                icon = Icons.Default.Receipt,
                actionButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { navController.navigate("add_earning") }) {
                            Text("Add earning")
                        }
                        OutlinedButton(onClick = { navController.navigate("add_transaction") }) {
                            Text("Add spending")
                        }
                    }
                },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "All Transactions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search description or notes") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = typeFilter == TransactionListFilter.All,
                            onClick = { typeFilterKey = TransactionListFilter.All.name },
                            label = { Text("All") }
                        )
                        FilterChip(
                            selected = typeFilter == TransactionListFilter.Income,
                            onClick = { typeFilterKey = TransactionListFilter.Income.name },
                            label = { Text("Earnings") }
                        )
                        FilterChip(
                            selected = typeFilter == TransactionListFilter.Expense,
                            onClick = { typeFilterKey = TransactionListFilter.Expense.name },
                            label = { Text("Spending") }
                        )
                    }
                }

                if (filteredTransactions.isEmpty()) {
                    item {
                        Text(
                            text = "No transactions match your search or filters.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(filteredTransactions, key = { it.id }) { transaction ->
                        TransactionCard(
                            transaction = transaction,
                            onEdit = {
                                navController.navigate("edit_transaction/${transaction.id}")
                            },
                            onDelete = { transactionViewModel.deleteTransaction(transaction) }
                        )
                    }
                }
            }
        }
    }
}

private enum class TransactionListFilter {
    All, Income, Expense
}

@Composable
private fun TransactionCard(
    transaction: com.example.personalfinancecompanionmobileapp.data.database.Transaction,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.description,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = formatDate(transaction.date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatCurrency(
                            if (transaction.type == com.example.personalfinancecompanionmobileapp.data.database.TransactionType.INCOME) 
                                transaction.amount 
                            else 
                                transaction.amount.negate()
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (transaction.type == com.example.personalfinancecompanionmobileapp.data.database.TransactionType.INCOME) 
                            androidx.compose.ui.graphics.Color(0xFF4CAF50) 
                        else 
                            androidx.compose.ui.graphics.Color(0xFFF44336)
                    )
                    
                    IconButton(
                        onClick = { expanded = !expanded }
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More options"
                        )
                    }
                }
            }

            if (transaction.note != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = transaction.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = {
                        expanded = false
                        onEdit()
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete") },
                    onClick = {
                        expanded = false
                        onDelete()
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                )
            }
        }
    }
}

private fun formatCurrency(amount: java.math.BigDecimal): String {
    val formatter = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US)
    return formatter.format(amount)
}

private fun formatDate(date: java.util.Date): String {
    val formatter = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return formatter.format(date)
}
