package com.example.personalfinancecompanionmobileapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.Date

@Dao
interface SavingsChallengeDao {
    @Query("DELETE FROM savings_challenges")
    suspend fun deleteAllChallenges()

    @Query("SELECT * FROM savings_challenges WHERE isActive = 1 ORDER BY startDate DESC")
    fun getActiveChallenges(): Flow<List<SavingsChallenge>>

    @Query("SELECT * FROM savings_challenges WHERE isCompleted = 1 ORDER BY endDate DESC")
    fun getCompletedChallenges(): Flow<List<SavingsChallenge>>

    @Query("SELECT * FROM savings_challenges WHERE id = :id")
    suspend fun getChallengeById(id: Long): SavingsChallenge?

    @Query("SELECT * FROM savings_challenges WHERE challengeType = :type AND isActive = 1 LIMIT 1")
    suspend fun getActiveChallengeByType(type: ChallengeType): SavingsChallenge?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: SavingsChallenge): Long

    @Update
    suspend fun updateChallenge(challenge: SavingsChallenge)

    @Delete
    suspend fun deleteChallenge(challenge: SavingsChallenge)

    @Query("DELETE FROM savings_challenges WHERE id = :id")
    suspend fun deleteChallengeById(id: Long)

    @Query("UPDATE savings_challenges SET isActive = 0 WHERE id = :id")
    suspend fun deactivateChallenge(id: Long)

    @Query("UPDATE savings_challenges SET isCompleted = 1, isActive = 0 WHERE id = :id")
    suspend fun completeChallenge(id: Long)

    @Query("SELECT COUNT(*) FROM savings_challenges WHERE isCompleted = 1")
    suspend fun getCompletedChallengesCount(): Int

    @Query("SELECT SUM(currentAmount) FROM savings_challenges WHERE isActive = 1")
    suspend fun getTotalActiveSavings(): BigDecimal?
}
