package com.example.personalfinancecompanionmobileapp.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.util.Date

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val categoryId: Long,
    val amount: BigDecimal,
    val spent: BigDecimal = BigDecimal.ZERO,
    val period: BudgetPeriod,
    val startDate: Date,
    val endDate: Date,
    val isActive: Boolean = true
)

enum class BudgetPeriod {
    WEEKLY, MONTHLY, YEARLY
}
