package com.example.personalfinancecompanionmobileapp.data.database

import java.math.BigDecimal

data class FinancialAnalytics(
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val netIncome: BigDecimal,
    val savingsRate: Double,
    val topExpenseCategory: String,
    val averageTransactionAmount: BigDecimal,
    val transactionCount: Int
)
