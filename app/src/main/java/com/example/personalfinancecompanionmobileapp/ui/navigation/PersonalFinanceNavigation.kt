package com.example.personalfinancecompanionmobileapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.personalfinancecompanionmobileapp.ui.screens.DashboardScreen
import com.example.personalfinancecompanionmobileapp.ui.screens.TransactionsScreen
import com.example.personalfinancecompanionmobileapp.ui.screens.BudgetsScreen
import com.example.personalfinancecompanionmobileapp.ui.screens.CategoriesScreen
import com.example.personalfinancecompanionmobileapp.ui.screens.AddTransactionScreen
import com.example.personalfinancecompanionmobileapp.ui.screens.AddBudgetScreen
import com.example.personalfinancecompanionmobileapp.ui.screens.ChallengesScreen
import com.example.personalfinancecompanionmobileapp.ui.screens.InsightsScreen
import com.example.personalfinancecompanionmobileapp.ui.settings.SettingsScreen

@Composable
fun PersonalFinanceNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(navController = navController)
        }
        composable("transactions") {
            TransactionsScreen(navController = navController)
        }
        composable("budgets") {
            BudgetsScreen(navController = navController)
        }
        composable("categories") {
            CategoriesScreen(navController = navController)
        }
        composable("challenges") {
            ChallengesScreen(navController = navController)
        }
        composable("insights") {
            InsightsScreen(navController = navController)
        }
        composable("settings") {
            SettingsScreen(navController = navController)
        }
        composable("add_transaction") {
            AddTransactionScreen(
                navController = navController,
                editingTransactionId = null,
                startAsIncome = false
            )
        }
        composable("add_earning") {
            AddTransactionScreen(
                navController = navController,
                editingTransactionId = null,
                startAsIncome = true
            )
        }
        composable(
            route = "edit_transaction/{transactionId}",
            arguments = listOf(
                navArgument("transactionId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments!!.getLong("transactionId")
            AddTransactionScreen(
                navController = navController,
                editingTransactionId = transactionId
            )
        }
        composable("add_budget") {
            AddBudgetScreen(navController = navController)
        }
    }
}
