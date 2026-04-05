package com.example.personalfinancecompanionmobileapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.personalfinancecompanionmobileapp.ui.components.*
import com.example.personalfinancecompanionmobileapp.ui.dashboard.DashboardViewModel
import com.example.personalfinancecompanionmobileapp.ui.challenge.SavingsChallengeViewModel
import com.example.personalfinancecompanionmobileapp.ui.transaction.TransactionViewModel
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    transactionViewModel: TransactionViewModel = hiltViewModel(),
    dashboardViewModel: DashboardViewModel = hiltViewModel(),
    challengeViewModel: SavingsChallengeViewModel = hiltViewModel()
) {
    val transactions by transactionViewModel.transactions.collectAsState()
    val totalIncome by transactionViewModel.totalIncome.collectAsState()
    val totalExpenses by transactionViewModel.totalExpenses.collectAsState()
    val balance by transactionViewModel.balance.collectAsState()
    val isLoading by transactionViewModel.isLoading.collectAsState()
    
    val weeklyData by dashboardViewModel.weeklyData.collectAsState()
    val categoryBreakdown by dashboardViewModel.categoryBreakdown.collectAsState()
    val insights by dashboardViewModel.insights.collectAsState()
    val savingsGoal by dashboardViewModel.savingsGoal.collectAsState()
    
    val activeChallenges by challengeViewModel.activeChallenges.collectAsState()
    val completedChallengesCount by challengeViewModel.completedChallengesCount.collectAsState()

    // Set a default savings goal
    LaunchedEffect(Unit) {
        if (savingsGoal == BigDecimal.ZERO) {
            dashboardViewModel.setSavingsGoal(BigDecimal(1000))
        }
    }

    LaunchedEffect(transactions) {
        dashboardViewModel.refreshDashboard()
        challengeViewModel.refreshProgressFromTransactions()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Hi there! 👋",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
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
                currentRoute = "dashboard",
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
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    // Enhanced Balance Card with Animation
                    EnhancedBalanceCard(
                        balance = balance,
                        income = totalIncome,
                        expenses = totalExpenses
                    )
                }

                item {
                    // Weekly Spending Chart
                    if (weeklyData.isNotEmpty()) {
                        SpendingChart(data = weeklyData)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            title = "Add earning",
                            subtitle = "Salary, freelance…",
                            onClick = { navController.navigate("add_earning") },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCard(
                            title = "Add spending",
                            subtitle = "Food, bills…",
                            onClick = { navController.navigate("add_transaction") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    QuickActionCard(
                        title = "All transactions",
                        subtitle = "Search & edit history",
                        onClick = { navController.navigate("transactions") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    // Savings Progress
                    SavingsProgress(
                        current = balance,
                        goal = savingsGoal
                    )
                }

                item {
                    // Active Challenges Preview
                    if (activeChallenges.isNotEmpty()) {
                        Text(
                            text = "🎯 Active Challenges",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        
                        activeChallenges.take(2).forEach { challenge ->
                            val progress = challengeViewModel.getChallengeProgress(challenge)
                            val daysRemaining = challengeViewModel.getDaysRemaining(challenge)
                            
                            CompactChallengeCard(
                                challenge = challenge,
                                progress = progress,
                                daysRemaining = daysRemaining,
                                onClick = { navController.navigate("challenges") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        
                        if (activeChallenges.size > 2) {
                            TextButton(
                                onClick = { navController.navigate("challenges") },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("View All Challenges (${activeChallenges.size})")
                            }
                        }
                    } else {
                        // Create First Challenge CTA
                        Card(
                            onClick = { navController.navigate("challenges") },
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFF3E0)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFF9800),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Start Your First Challenge!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Make saving money fun and rewarding",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Default.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    // Category Breakdown
                    if (categoryBreakdown.isNotEmpty()) {
                        CategoryBreakdown(categories = categoryBreakdown)
                    }
                }

                item {
                    // Financial Insights
                    if (insights.isNotEmpty()) {
                        Column {
                            Text(
                                text = "💡 Insights",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            insights.take(3).forEach { insight ->
                                InsightCard(
                                    title = insight.title,
                                    insight = insight.message,
                                    type = insight.type
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }

                if (transactions.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    items(transactions.take(3)) { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            onClick = { navController.navigate("transactions") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnhancedBalanceCard(
    balance: BigDecimal,
    income: BigDecimal,
    expenses: BigDecimal,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Current Balance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = formatCurrency(balance),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = if (balance >= BigDecimal.ZERO)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Income",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatCurrency(income),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF4CAF50)
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = Color(0xFFF44336),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Expenses",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatCurrency(expenses),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF44336)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionItem(
    transaction: com.example.personalfinancecompanionmobileapp.data.database.Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                    Color(0xFF4CAF50) 
                else 
                    Color(0xFFF44336)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactChallengeCard(
    challenge: com.example.personalfinancecompanionmobileapp.data.database.SavingsChallenge,
    progress: Float,
    daysRemaining: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChallengeIcon(
                challengeType = challenge.challengeType,
                difficulty = challenge.difficulty,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .width(60.dp)
                            .height(4.dp),
                        color = dashboardChallengeProgressColor(progress, challenge.difficulty)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (daysRemaining > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${daysRemaining}d left",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun dashboardChallengeProgressColor(
    progress: Float,
    difficulty: com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty
): Color {
    return when {
        progress >= 1.0f -> Color(0xFF4CAF50)
        progress >= 0.75f -> Color(0xFF8BC34A)
        progress >= 0.5f -> Color(0xFFFF9800)
        progress >= 0.25f -> Color(0xFFFF5722)
        else -> Color(0xFFF44336)
    }
}

private fun formatCurrency(amount: BigDecimal): String {
    val formatter = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US)
    return formatter.format(amount)
}

private fun formatDate(date: java.util.Date): String {
    val formatter = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return formatter.format(date)
}
