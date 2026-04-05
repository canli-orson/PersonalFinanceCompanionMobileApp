package com.example.personalfinancecompanionmobileapp.data.database

import androidx.room.TypeConverter
import java.math.BigDecimal
import java.util.Date

class Converters {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? {
        return value?.let { BigDecimal(it) }
    }

    @TypeConverter
    fun fromDate(value: Date?): Long? {
        return value?.time
    }

    @TypeConverter
    fun toDate(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String {
        return type.name
    }

    @TypeConverter
    fun toTransactionType(type: String): TransactionType {
        return TransactionType.valueOf(type)
    }

    @TypeConverter
    fun fromBudgetPeriod(period: BudgetPeriod): String {
        return period.name
    }

    @TypeConverter
    fun toBudgetPeriod(period: String): BudgetPeriod {
        return BudgetPeriod.valueOf(period)
    }

    @TypeConverter
    fun fromChallengeType(type: ChallengeType): String {
        return type.name
    }

    @TypeConverter
    fun toChallengeType(type: String): ChallengeType {
        return ChallengeType.valueOf(type)
    }

    @TypeConverter
    fun fromChallengeDifficulty(difficulty: ChallengeDifficulty): String {
        return difficulty.name
    }

    @TypeConverter
    fun toChallengeDifficulty(difficulty: String): ChallengeDifficulty {
        return ChallengeDifficulty.valueOf(difficulty)
    }
}
