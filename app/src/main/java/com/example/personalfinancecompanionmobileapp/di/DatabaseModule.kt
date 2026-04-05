package com.example.personalfinancecompanionmobileapp.di

import android.content.Context
import androidx.room.Room
import com.example.personalfinancecompanionmobileapp.data.database.AppDatabase
import com.example.personalfinancecompanionmobileapp.data.database.BudgetDao
import com.example.personalfinancecompanionmobileapp.data.database.CategoryDao
import com.example.personalfinancecompanionmobileapp.data.database.TransactionDao
import com.example.personalfinancecompanionmobileapp.data.database.SavingsChallengeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "personal_finance_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideBudgetDao(database: AppDatabase): BudgetDao {
        return database.budgetDao()
    }

    @Provides
    fun provideSavingsChallengeDao(database: AppDatabase): SavingsChallengeDao {
        return database.savingsChallengeDao()
    }
}
