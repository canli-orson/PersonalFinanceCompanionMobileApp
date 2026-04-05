package com.example.personalfinancecompanionmobileapp.di

import android.content.Context
import com.example.personalfinancecompanionmobileapp.data.api.SimulatedApiService
import com.example.personalfinancecompanionmobileapp.data.database.BudgetDao
import com.example.personalfinancecompanionmobileapp.data.database.CategoryDao
import com.example.personalfinancecompanionmobileapp.data.database.SavingsChallengeDao
import com.example.personalfinancecompanionmobileapp.data.database.TransactionDao
import com.example.personalfinancecompanionmobileapp.data.repository.SavingsChallengeRepository
import com.example.personalfinancecompanionmobileapp.data.repository.TransactionRepository
import com.example.personalfinancecompanionmobileapp.data.repository.CategoryRepository
import com.example.personalfinancecompanionmobileapp.data.repository.BudgetRepository
import com.example.personalfinancecompanionmobileapp.data.repository.UnifiedDataRepository
import com.example.personalfinancecompanionmobileapp.data.sync.DataSyncManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataLayerModule {

    @Provides
    @Singleton
    fun provideSimulatedApiService(): SimulatedApiService {
        return SimulatedApiService()
    }

    @Provides
    @Singleton
    fun provideUnifiedDataRepository(
        apiService: SimulatedApiService,
        transactionDao: TransactionDao,
        categoryDao: CategoryDao,
        budgetDao: BudgetDao,
        savingsChallengeDao: SavingsChallengeDao
    ): UnifiedDataRepository {
        return UnifiedDataRepository(
            apiService = apiService,
            transactionDao = transactionDao,
            categoryDao = categoryDao,
            budgetDao = budgetDao,
            savingsChallengeDao = savingsChallengeDao
        )
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao
    ): TransactionRepository {
        return TransactionRepository(transactionDao)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(
        categoryDao: CategoryDao
    ): CategoryRepository {
        return CategoryRepository(categoryDao)
    }

    @Provides
    @Singleton
    fun provideBudgetRepository(
        budgetDao: BudgetDao
    ): BudgetRepository {
        return BudgetRepository(budgetDao)
    }

    @Provides
    @Singleton
    fun provideSavingsChallengeRepository(
        savingsChallengeDao: SavingsChallengeDao
    ): SavingsChallengeRepository {
        return SavingsChallengeRepository(savingsChallengeDao)
    }

    @Provides
    @Singleton
    fun provideDataSyncManager(
        @ApplicationContext context: Context,
        unifiedRepository: UnifiedDataRepository
    ): DataSyncManager {
        return DataSyncManager(context, unifiedRepository)
    }
}
