package com.example.personalfinancecompanionmobileapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalFinanceBottomNavigation(
    currentRoute: String,
    onNavigationSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Home, contentDescription = "Dashboard") },
            label = { Text("Dashboard") },
            selected = currentRoute == "dashboard",
            onClick = { onNavigationSelected("dashboard") }
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = "Transactions") },
            label = { Text("Transactions") },
            selected = currentRoute == "transactions",
            onClick = { onNavigationSelected("transactions") }
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.EmojiEvents, contentDescription = "Challenges") },
            label = { Text("Challenges") },
            selected = currentRoute == "challenges",
            onClick = { onNavigationSelected("challenges") }
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.BarChart, contentDescription = "Insights") },
            label = { Text("Insights") },
            selected = currentRoute == "insights",
            onClick = { onNavigationSelected("insights") }
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            selected = currentRoute == "settings",
            onClick = { onNavigationSelected("settings") }
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.AccountBalance, contentDescription = "Budgets") },
            label = { Text("Budgets") },
            selected = currentRoute == "budgets",
            onClick = { onNavigationSelected("budgets") }
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Category, contentDescription = "Categories") },
            label = { Text("Categories") },
            selected = currentRoute == "categories",
            onClick = { onNavigationSelected("categories") }
        )
    }
}

@Composable
fun FloatingActionButtonWithMenu(
    onAddEarning: () -> Unit,
    onAddSpending: () -> Unit,
    onAddBudget: () -> Unit,
    onAddChallenge: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    MobileFloatingActionMenu(
        onAddEarning = onAddEarning,
        onAddSpending = onAddSpending,
        onAddBudget = onAddBudget,
        onAddChallenge = onAddChallenge,
        modifier = modifier
    )
}

@Composable
fun EmptyStateScreen(
    title: String,
    description: String,
    icon: ImageVector,
    actionButton: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    MobileEmptyState(
        title = title,
        description = description,
        icon = icon,
        actionButton = actionButton,
        modifier = modifier
    )
}
