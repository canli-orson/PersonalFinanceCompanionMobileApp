package com.example.personalfinancecompanionmobileapp.data.repository

import com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty
import com.example.personalfinancecompanionmobileapp.data.database.ChallengeType
import com.example.personalfinancecompanionmobileapp.data.database.SavingsChallenge
import com.example.personalfinancecompanionmobileapp.data.database.SavingsChallengeDao
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavingsChallengeRepository @Inject constructor(
    private val savingsChallengeDao: SavingsChallengeDao
) {
    fun getActiveChallenges(): Flow<List<SavingsChallenge>> = 
        savingsChallengeDao.getActiveChallenges()

    fun getCompletedChallenges(): Flow<List<SavingsChallenge>> = 
        savingsChallengeDao.getCompletedChallenges()

    suspend fun getChallengeById(id: Long): SavingsChallenge? = 
        savingsChallengeDao.getChallengeById(id)

    suspend fun getActiveChallengeByType(type: ChallengeType): SavingsChallenge? = 
        savingsChallengeDao.getActiveChallengeByType(type)

    suspend fun insertChallenge(challenge: SavingsChallenge): Long = 
        savingsChallengeDao.insertChallenge(challenge)

    suspend fun updateChallenge(challenge: SavingsChallenge) = 
        savingsChallengeDao.updateChallenge(challenge)

    suspend fun deleteChallenge(challenge: SavingsChallenge) = 
        savingsChallengeDao.deleteChallenge(challenge)

    suspend fun deactivateChallenge(id: Long) = 
        savingsChallengeDao.deactivateChallenge(id)

    suspend fun completeChallenge(id: Long) = 
        savingsChallengeDao.completeChallenge(id)

    suspend fun getCompletedChallengesCount(): Int = 
        savingsChallengeDao.getCompletedChallengesCount()

    suspend fun getTotalActiveSavings(): BigDecimal = 
        savingsChallengeDao.getTotalActiveSavings() ?: BigDecimal.ZERO

    // Factory methods for creating different types of challenges
    fun createMonthlySavingsChallenge(
        title: String,
        targetAmount: BigDecimal,
        difficulty: ChallengeDifficulty = ChallengeDifficulty.MEDIUM
    ): SavingsChallenge {
        val calendar = Calendar.getInstance()
        val startDate = calendar.time
        
        calendar.add(Calendar.MONTH, 1)
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        val endDate = calendar.time

        return SavingsChallenge(
            title = title,
            description = "Save $targetAmount this month",
            targetAmount = targetAmount,
            startDate = startDate,
            endDate = endDate,
            challengeType = ChallengeType.MONTHLY_SAVINGS,
            difficulty = difficulty
        )
    }

    fun createNoSpendChallenge(
        days: Int,
        difficulty: ChallengeDifficulty = ChallengeDifficulty.HARD
    ): SavingsChallenge {
        val calendar = Calendar.getInstance()
        val startDate = calendar.time
        
        calendar.add(Calendar.DAY_OF_MONTH, days)
        val endDate = calendar.time

        return SavingsChallenge(
            title = "No-Spend Challenge",
            description = "Don't spend any money for $days days",
            targetAmount = BigDecimal.ZERO,
            startDate = startDate,
            endDate = endDate,
            challengeType = ChallengeType.NO_SPEND_DAYS,
            difficulty = difficulty
        )
    }

    fun createDailySavingsChallenge(
        dailyAmount: BigDecimal,
        days: Int = 30,
        difficulty: ChallengeDifficulty = ChallengeDifficulty.MEDIUM
    ): SavingsChallenge {
        val calendar = Calendar.getInstance()
        val startDate = calendar.time
        
        calendar.add(Calendar.DAY_OF_MONTH, days)
        val endDate = calendar.time

        return SavingsChallenge(
            title = "Daily Savings Challenge",
            description = "Save $dailyAmount every day for $days days",
            targetAmount = dailyAmount.multiply(BigDecimal(days)),
            startDate = startDate,
            endDate = endDate,
            challengeType = ChallengeType.DAILY_SAVINGS,
            difficulty = difficulty
        )
    }

    fun createCategoryLimitChallenge(
        categoryId: Long,
        categoryName: String,
        limitAmount: BigDecimal,
        difficulty: ChallengeDifficulty = ChallengeDifficulty.MEDIUM
    ): SavingsChallenge {
        val calendar = Calendar.getInstance()
        val startDate = calendar.time
        
        calendar.add(Calendar.MONTH, 1)
        val endDate = calendar.time

        return SavingsChallenge(
            title = "$categoryName Limit Challenge",
            description = "Keep $categoryName spending under $limitAmount this month",
            targetAmount = limitAmount,
            startDate = startDate,
            endDate = endDate,
            challengeType = ChallengeType.CATEGORY_LIMIT,
            difficulty = difficulty
        )
    }

    fun createPercentageSavingsChallenge(
        percentage: Int,
        difficulty: ChallengeDifficulty = ChallengeDifficulty.EASY
    ): SavingsChallenge {
        val calendar = Calendar.getInstance()
        val startDate = calendar.time
        
        calendar.add(Calendar.MONTH, 1)
        val endDate = calendar.time

        return SavingsChallenge(
            title = "$percentage% Savings Challenge",
            description = "Save $percentage% of your income this month",
            targetAmount = BigDecimal.ZERO, // Will be calculated based on actual income
            startDate = startDate,
            endDate = endDate,
            challengeType = ChallengeType.PERCENTAGE_SAVINGS,
            difficulty = difficulty
        )
    }
}
