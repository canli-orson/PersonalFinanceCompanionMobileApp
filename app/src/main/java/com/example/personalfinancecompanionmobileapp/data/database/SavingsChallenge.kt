package com.example.personalfinancecompanionmobileapp.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.util.Date

@Entity(tableName = "savings_challenges")
data class SavingsChallenge(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val targetAmount: BigDecimal,
    val currentAmount: BigDecimal = BigDecimal.ZERO,
    val startDate: Date,
    val endDate: Date,
    val challengeType: ChallengeType,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val streakDays: Int = 0,
    val lastContributionDate: Date? = null,
    val difficulty: ChallengeDifficulty
)

enum class ChallengeType {
    MONTHLY_SAVINGS,           // Save X amount this month
    NO_SPEND_DAYS,             // No spending for X days
    CATEGORY_LIMIT,              // Limit spending in specific category
    DAILY_SAVINGS,             // Save X amount daily
    PERCENTAGE_SAVINGS,         // Save X% of income
    MILESTONE_CHALLENGE         // Reach specific savings milestone
}

enum class ChallengeDifficulty {
    EASY, MEDIUM, HARD, EXTREME
}
