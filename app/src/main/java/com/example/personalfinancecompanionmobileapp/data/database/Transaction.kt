package com.example.personalfinancecompanionmobileapp.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.util.Date

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: BigDecimal,
    val description: String,
    val categoryId: Long,
    val date: Date,
    val type: TransactionType,
    val note: String? = null
)

enum class TransactionType {
    INCOME, EXPENSE
}
