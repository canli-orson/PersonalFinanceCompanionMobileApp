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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.personalfinancecompanionmobileapp.ui.challenge.SavingsChallengeViewModel
import com.example.personalfinancecompanionmobileapp.ui.components.*
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengesScreen(
    navController: NavController,
    challengeViewModel: SavingsChallengeViewModel = hiltViewModel()
) {
    val activeChallenges by challengeViewModel.activeChallenges.collectAsState()
    val completedChallenges by challengeViewModel.completedChallenges.collectAsState()
    val isLoading by challengeViewModel.isLoading.collectAsState()
    val totalActiveSavings by challengeViewModel.totalActiveSavings.collectAsState()
    val completedChallengesCount by challengeViewModel.completedChallengesCount.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Savings Challenges") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Create Challenge")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Challenge")
            }
        },
        bottomBar = {
            PersonalFinanceBottomNavigation(
                currentRoute = "challenges",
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
                    ChallengeStatsCard(
                        activeChallenges = activeChallenges.size,
                        completedChallenges = completedChallengesCount,
                        totalSavings = totalActiveSavings
                    )
                }

                item {
                    Text(
                        text = "🎯 Active Challenges",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (activeChallenges.isEmpty()) {
                    item {
                        EmptyStateScreen(
                            title = "No Active Challenges",
                            description = "Start a savings challenge to make saving money more fun and motivating!",
                            icon = Icons.Default.EmojiEvents,
                            actionButton = {
                                Button(onClick = { showCreateDialog = true }) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Create Challenge")
                                }
                            }
                        )
                    }
                } else {
                    items(activeChallenges) { challenge ->
                        val progress = challengeViewModel.getChallengeProgress(challenge)
                        val daysRemaining = challengeViewModel.getDaysRemaining(challenge)
                        
                        ChallengeCard(
                            challenge = challenge,
                            progress = progress,
                            daysRemaining = daysRemaining,
                            onProgress = { /* Navigate to details */ },
                            onComplete = { 
                                challengeViewModel.completeChallenge(challenge.id)
                            },
                            onDelete = { 
                                challengeViewModel.deleteChallenge(challenge)
                            }
                        )
                    }
                }

                if (completedChallenges.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "✅ Completed Challenges",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(completedChallenges.take(3)) { challenge ->
                        CompletedChallengeCard(
                            challenge = challenge,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    // Create Challenge Dialog
    if (showCreateDialog) {
        CreateChallengeDialog(
            onDismiss = { showCreateDialog = false },
            onMonthlySavings = { amount ->
                challengeViewModel.createMonthlySavingsChallenge(amount)
                showCreateDialog = false
            },
            onNoSpend = { days ->
                challengeViewModel.createNoSpendChallenge(days)
                showCreateDialog = false
            },
            onDailySavings = { amount, days ->
                challengeViewModel.createDailySavingsChallenge(amount, days)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CompletedChallengeCard(
    challenge: com.example.personalfinancecompanionmobileapp.data.database.SavingsChallenge,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E8)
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
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Completed on ${formatDate(challenge.endDate)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = formatCurrency(challenge.currentAmount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateChallengeDialog(
    onDismiss: () -> Unit,
    onMonthlySavings: (BigDecimal) -> Unit,
    onNoSpend: (Int) -> Unit,
    onDailySavings: (BigDecimal, Int) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var monthlyAmount by remember { mutableStateOf("") }
    var noSpendDays by remember { mutableStateOf("7") }
    var dailyAmount by remember { mutableStateOf("") }
    var dailyDays by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Create Savings Challenge",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tab Selection
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Monthly") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("No Spend") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Daily") }
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tab Content
                when (selectedTab) {
                    0 -> {
                        OutlinedTextField(
                            value = monthlyAmount,
                            onValueChange = { monthlyAmount = it },
                            label = { Text("Monthly Savings Goal") },
                            placeholder = { Text("500.00") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Default.AttachMoney, contentDescription = null)
                            }
                        )
                    }
                    1 -> {
                        OutlinedTextField(
                            value = noSpendDays,
                            onValueChange = { noSpendDays = it },
                            label = { Text("No Spend Days") },
                            placeholder = { Text("7") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Default.CalendarToday, contentDescription = null)
                            }
                        )
                    }
                    2 -> {
                        OutlinedTextField(
                            value = dailyAmount,
                            onValueChange = { dailyAmount = it },
                            label = { Text("Daily Savings Amount") },
                            placeholder = { Text("10.00") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Default.AttachMoney, contentDescription = null)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = dailyDays,
                            onValueChange = { dailyDays = it },
                            label = { Text("Number of Days") },
                            placeholder = { Text("30") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Default.CalendarToday, contentDescription = null)
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = {
                            when (selectedTab) {
                                0 -> monthlyAmount.toBigDecimalOrNull()?.let { onMonthlySavings(it) }
                                1 -> noSpendDays.toIntOrNull()?.let { onNoSpend(it) }
                                2 -> {
                                    val amount = dailyAmount.toBigDecimalOrNull()
                                    val days = dailyDays.toIntOrNull()
                                    if (amount != null && days != null) {
                                        onDailySavings(amount, days)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Create")
                    }
                }
            }
        }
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
