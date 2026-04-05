package com.example.personalfinancecompanionmobileapp.ui.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.data.database.ChallengeDifficulty
import com.example.personalfinancecompanionmobileapp.data.database.ChallengeType
import com.example.personalfinancecompanionmobileapp.data.database.SavingsChallenge
import com.example.personalfinancecompanionmobileapp.data.repository.SavingsChallengeRepository
import com.example.personalfinancecompanionmobileapp.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import java.math.BigDecimal
import java.util.*
import javax.inject.Inject

@HiltViewModel
class SavingsChallengeViewModel @Inject constructor(
    private val challengeRepository: SavingsChallengeRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _activeChallenges = MutableStateFlow<List<SavingsChallenge>>(emptyList())
    val activeChallenges: StateFlow<List<SavingsChallenge>> = _activeChallenges.asStateFlow()

    private val _completedChallenges = MutableStateFlow<List<SavingsChallenge>>(emptyList())
    val completedChallenges: StateFlow<List<SavingsChallenge>> = _completedChallenges.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _totalActiveSavings = MutableStateFlow(BigDecimal.ZERO)
    val totalActiveSavings: StateFlow<BigDecimal> = _totalActiveSavings.asStateFlow()

    private val _completedChallengesCount = MutableStateFlow(0)
    val completedChallengesCount: StateFlow<Int> = _completedChallengesCount.asStateFlow()

    init {
        loadChallenges()
    }

    private fun loadChallenges() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                supervisorScope {
                    launch {
                        challengeRepository.getActiveChallenges().collect { challenges ->
                            _activeChallenges.value = challenges
                            updateChallengeProgress(challenges)
                            _isLoading.value = false
                        }
                    }
                    launch {
                        challengeRepository.getCompletedChallenges().collect { challenges ->
                            _completedChallenges.value = challenges
                            loadStatistics()
                            _isLoading.value = false
                        }
                    }
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    private suspend fun loadStatistics() {
        _totalActiveSavings.value = challengeRepository.getTotalActiveSavings()
        _completedChallengesCount.value = challengeRepository.getCompletedChallengesCount()
    }

    private fun updateChallengeProgress(challenges: List<SavingsChallenge>) {
        viewModelScope.launch {
            challenges.forEach { challenge ->
                when (challenge.challengeType) {
                    ChallengeType.MONTHLY_SAVINGS -> updateMonthlySavingsProgress(challenge)
                    ChallengeType.NO_SPEND_DAYS -> updateNoSpendProgress(challenge)
                    ChallengeType.DAILY_SAVINGS -> updateDailySavingsProgress(challenge)
                    ChallengeType.CATEGORY_LIMIT -> updateCategoryLimitProgress(challenge)
                    ChallengeType.PERCENTAGE_SAVINGS -> updatePercentageSavingsProgress(challenge)
                    ChallengeType.MILESTONE_CHALLENGE -> updateMilestoneProgress(challenge)
                }
            }
        }
    }

    private suspend fun updateMonthlySavingsProgress(challenge: SavingsChallenge) {
        val calendar = Calendar.getInstance()
        calendar.time = challenge.startDate
        val monthStart = calendar.time
        
        calendar.time = Date()
        val now = calendar.time

        val monthlyIncome = transactionRepository.getTotalIncome(monthStart, now)
        val monthlyExpenses = transactionRepository.getTotalExpenses(monthStart, now)
        val currentSavings = monthlyIncome - monthlyExpenses

        val updatedChallenge = challenge.copy(
            currentAmount = currentSavings,
            isCompleted = currentSavings >= challenge.targetAmount
        )

        if (updatedChallenge.currentAmount != challenge.currentAmount) {
            challengeRepository.updateChallenge(updatedChallenge)
        }
    }

    private suspend fun updateNoSpendProgress(challenge: SavingsChallenge) {
        val calendar = Calendar.getInstance()
        calendar.time = challenge.startDate
        val challengeStart = calendar.time
        
        calendar.time = Date()
        val now = calendar.time

        val expensesDuringChallenge = transactionRepository.getTotalExpenses(challengeStart, now)
        val hasSpent = expensesDuringChallenge > BigDecimal.ZERO

        val daysElapsed = ((now.time - challenge.startDate.time) / (1000 * 60 * 60 * 24)).toInt()
        val streakDays = if (hasSpent) 0 else daysElapsed

        val updatedChallenge = challenge.copy(
            currentAmount = BigDecimal.ZERO,
            streakDays = streakDays,
            isCompleted = daysElapsed >= ((challenge.endDate.time - challenge.startDate.time) / (1000 * 60 * 60 * 24)).toInt()
        )

        challengeRepository.updateChallenge(updatedChallenge)
    }

    private suspend fun updateDailySavingsProgress(challenge: SavingsChallenge) {
        val calendar = Calendar.getInstance()
        calendar.time = challenge.startDate
        val challengeStart = calendar.time
        
        calendar.time = Date()
        val now = calendar.time

        val incomeDuringChallenge = transactionRepository.getTotalIncome(challengeStart, now)
        val expensesDuringChallenge = transactionRepository.getTotalExpenses(challengeStart, now)
        val currentSavings = incomeDuringChallenge - expensesDuringChallenge

        val daysElapsed = ((now.time - challenge.startDate.time) / (1000 * 60 * 60 * 24)).toInt() + 1
        val expectedSavings = challenge.targetAmount.divide(BigDecimal(((challenge.endDate.time - challenge.startDate.time) / (1000 * 60 * 60 * 24)).toInt() + 1), java.math.MathContext.DECIMAL64).multiply(BigDecimal(daysElapsed))

        val updatedChallenge = challenge.copy(
            currentAmount = currentSavings,
            streakDays = if (currentSavings >= expectedSavings) daysElapsed else 0
        )

        challengeRepository.updateChallenge(updatedChallenge)
    }

    private suspend fun updateCategoryLimitProgress(challenge: SavingsChallenge) {
        // This would need categoryId in the challenge - for now, using placeholder logic
        val calendar = Calendar.getInstance()
        calendar.time = challenge.startDate
        val monthStart = calendar.time
        
        calendar.time = Date()
        val now = calendar.time

        // This would need to be implemented with actual categoryId
        val currentSpending = BigDecimal.ZERO // Placeholder

        val updatedChallenge = challenge.copy(
            currentAmount = currentSpending,
            isCompleted = currentSpending <= challenge.targetAmount
        )

        challengeRepository.updateChallenge(updatedChallenge)
    }

    private suspend fun updatePercentageSavingsProgress(challenge: SavingsChallenge) {
        val calendar = Calendar.getInstance()
        calendar.time = challenge.startDate
        val monthStart = calendar.time
        
        calendar.time = Date()
        val now = calendar.time

        val monthlyIncome = transactionRepository.getTotalIncome(monthStart, now)
        val monthlyExpenses = transactionRepository.getTotalExpenses(monthStart, now)
        val currentSavings = monthlyIncome - monthlyExpenses

        // Extract percentage from title (e.g., "20% Savings Challenge")
        val percentage = challenge.title.replace("% Savings Challenge", "").toIntOrNull() ?: 20
        val targetSavings = monthlyIncome.multiply(BigDecimal(percentage)).divide(BigDecimal(100), java.math.MathContext.DECIMAL64)

        val updatedChallenge = challenge.copy(
            targetAmount = targetSavings,
            currentAmount = currentSavings,
            isCompleted = currentSavings >= targetSavings
        )

        challengeRepository.updateChallenge(updatedChallenge)
    }

    private suspend fun updateMilestoneProgress(challenge: SavingsChallenge) {
        val calendar = Calendar.getInstance()
        calendar.time = challenge.startDate
        val challengeStart = calendar.time
        
        calendar.time = Date()
        val now = calendar.time

        val incomeDuringChallenge = transactionRepository.getTotalIncome(challengeStart, now)
        val expensesDuringChallenge = transactionRepository.getTotalExpenses(challengeStart, now)
        val currentSavings = incomeDuringChallenge - expensesDuringChallenge

        val updatedChallenge = challenge.copy(
            currentAmount = currentSavings,
            isCompleted = currentSavings >= challenge.targetAmount
        )

        challengeRepository.updateChallenge(updatedChallenge)
    }

    fun createMonthlySavingsChallenge(targetAmount: BigDecimal) {
        viewModelScope.launch {
            val challenge = challengeRepository.createMonthlySavingsChallenge(
                title = "Monthly Savings Challenge",
                targetAmount = targetAmount
            )
            challengeRepository.insertChallenge(challenge)
        }
    }

    fun createNoSpendChallenge(days: Int) {
        viewModelScope.launch {
            val challenge = challengeRepository.createNoSpendChallenge(days)
            challengeRepository.insertChallenge(challenge)
        }
    }

    fun createDailySavingsChallenge(dailyAmount: BigDecimal, days: Int) {
        viewModelScope.launch {
            val challenge = challengeRepository.createDailySavingsChallenge(dailyAmount, days)
            challengeRepository.insertChallenge(challenge)
        }
    }

    fun completeChallenge(challengeId: Long) {
        viewModelScope.launch {
            challengeRepository.completeChallenge(challengeId)
            loadStatistics()
        }
    }

    fun deleteChallenge(challenge: SavingsChallenge) {
        viewModelScope.launch {
            challengeRepository.deleteChallenge(challenge)
        }
    }

    fun getChallengeProgress(challenge: SavingsChallenge): Float {
        return if (challenge.targetAmount > BigDecimal.ZERO) {
            (challenge.currentAmount.toFloat() / challenge.targetAmount.toFloat()).coerceIn(0f, 1f)
        } else {
            // For no-spend challenges, calculate based on time
            val totalDays = ((challenge.endDate.time - challenge.startDate.time) / (1000 * 60 * 60 * 24)).toFloat()
            val elapsedDays = ((Date().time - challenge.startDate.time) / (1000 * 60 * 60 * 24)).toFloat()
            (elapsedDays / totalDays).coerceIn(0f, 1f)
        }
    }

    fun getDaysRemaining(challenge: SavingsChallenge): Int {
        val remainingMs = challenge.endDate.time - Date().time
        return (remainingMs / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
    }

    /** Recompute progress when transactions change (challenge Flow does not depend on transactions). */
    fun refreshProgressFromTransactions() {
        val active = _activeChallenges.value
        if (active.isNotEmpty()) {
            updateChallengeProgress(active)
        }
        viewModelScope.launch { loadStatistics() }
    }
}
