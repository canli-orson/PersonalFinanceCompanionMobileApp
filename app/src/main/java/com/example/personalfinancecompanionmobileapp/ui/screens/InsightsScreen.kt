package com.example.personalfinancecompanionmobileapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.personalfinancecompanionmobileapp.ui.components.*
import com.example.personalfinancecompanionmobileapp.ui.insights.InsightsViewModel
import com.example.personalfinancecompanionmobileapp.ui.transaction.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    navController: NavController,
    insightsViewModel: InsightsViewModel = hiltViewModel(),
    transactionViewModel: TransactionViewModel = hiltViewModel()
) {
    val insightsData by insightsViewModel.insightsData.collectAsState()
    val selectedPeriod by insightsViewModel.selectedPeriod.collectAsState()
    val isLoading by insightsViewModel.isLoading.collectAsState()
    val transactions by transactionViewModel.transactions.collectAsState()

    LaunchedEffect(transactions) {
        insightsViewModel.loadInsights()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Insights") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    PeriodSelector(
                        currentPeriod = selectedPeriod,
                        onPeriodSelected = insightsViewModel::changePeriod
                    )
                }
            )
        },
        bottomBar = {
            PersonalFinanceBottomNavigation(
                currentRoute = "insights",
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
            insightsData?.let { data ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Financial Overview
                    InsightsOverviewCard(
                        totalIncome = data.totalIncome,
                        totalExpenses = data.totalExpenses,
                        netSavings = data.netSavings,
                        averageDailySpending = data.averageDailySpending
                    )

                    // Weekly Comparison
                    WeeklyComparisonCard(
                        comparison = data.weeklyComparison
                    )

                    // Category Breakdown
                    if (data.categoryBreakdown.isNotEmpty()) {
                        CategoryBreakdownCard(
                            categories = data.categoryBreakdown,
                            highestSpendingCategory = data.highestSpendingCategory
                        )
                    }

                    // Monthly Trend
                    if (data.monthlyTrend.isNotEmpty()) {
                        MonthlyTrendChart(
                            data = data.monthlyTrend
                        )
                    }

                    // Transaction Patterns
                    TransactionPatternsCard(
                        patterns = data.transactionPatterns
                    )
                }
            } ?: run {
                // Empty state
                EmptyStateScreen(
                    title = "No data yet",
                    description = "Add at least one earning or spending entry to see insights for this period.",
                    icon = Icons.Default.Analytics,
                    actionButton = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { navController.navigate("add_earning") }) {
                                Text("Add earning")
                            }
                            OutlinedButton(onClick = { navController.navigate("add_transaction") }) {
                                Text("Add spending")
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PeriodSelector(
    currentPeriod: com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod,
    onPeriodSelected: (com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Box {
        TextButton(
            onClick = { expanded = !expanded }
        ) {
            Text(getPeriodDisplayName(currentPeriod))
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
        }
        
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod.values().forEach { period ->
                DropdownMenuItem(
                    text = { Text(getPeriodDisplayName(period)) },
                    onClick = {
                        onPeriodSelected(period)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun getPeriodDisplayName(period: com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod): String {
    return when (period) {
        com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod.THIS_WEEK -> "This Week"
        com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod.LAST_WEEK -> "Last Week"
        com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod.THIS_MONTH -> "This Month"
        com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod.LAST_MONTH -> "Last Month"
        com.example.personalfinancecompanionmobileapp.ui.insights.InsightPeriod.THIS_YEAR -> "This Year"
    }
}
