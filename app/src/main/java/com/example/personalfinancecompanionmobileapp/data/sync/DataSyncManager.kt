package com.example.personalfinancecompanionmobileapp.data.sync

import android.content.Context
import androidx.work.*
import com.example.personalfinancecompanionmobileapp.data.repository.UnifiedDataRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataSyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val unifiedRepository: UnifiedDataRepository
) {
    
    companion object {
        const val SYNC_WORK_NAME = "DataSyncWorker"
        const val PERIODIC_SYNC_WORK_NAME = "PeriodicDataSyncWorker"
    }
    
    // Start periodic sync (every 6 hours)
    fun startPeriodicSync() {
        val periodicSyncRequest = PeriodicWorkRequestBuilder<PeriodicDataSyncWorker>(
            6, TimeUnit.HOURS
        ).build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_SYNC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicSyncRequest
        )
    }
    
    // Start immediate sync
    fun startImmediateSync() {
        val syncRequest = OneTimeWorkRequestBuilder<DataSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        
        WorkManager.getInstance(context).enqueueUniqueWork(
            SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }
    
    // Cancel all sync work
    fun cancelAllSync() {
        WorkManager.getInstance(context).cancelAllWorkByTag("sync")
    }
    
    // Check if sync is running
    fun isSyncRunning(): Boolean {
        val workInfos = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkLiveData(SYNC_WORK_NAME)
        return workInfos.value?.any { it.state == WorkInfo.State.RUNNING } == true
    }
}

// DataSyncWorker for background synchronization
class DataSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            // Sync all data types
            syncTransactions()
            syncCategories()
            syncBudgets()
            syncSavingsChallenges()
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
    
    private suspend fun syncTransactions() {
        // This would use the UnifiedDataRepository to sync transactions
        // Implementation would depend on dependency injection setup
    }
    
    private suspend fun syncCategories() {
        // Sync categories
    }
    
    private suspend fun syncBudgets() {
        // Sync budgets
    }
    
    private suspend fun syncSavingsChallenges() {
        // Sync savings challenges
    }
}

// PeriodicDataSyncWorker for regular background sync
class PeriodicDataSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            // Only sync if there's network connectivity
            if (isNetworkAvailable()) {
                // Perform lightweight sync
                syncEssentialData()
                Result.success()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }
    
    private fun isNetworkAvailable(): Boolean {
        // Check network connectivity
        return true // Simplified for demo
    }
    
    private suspend fun syncEssentialData() {
        // Sync only essential data to save battery
    }
}

// Sync status tracking
data class SyncStatus(
    val isSyncing: Boolean = false,
    val lastSyncTime: Long = 0,
    val pendingChanges: Int = 0,
    val syncErrors: List<String> = emptyList()
)

// Sync preferences for managing sync settings
class SyncPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val preferences = context.getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)
    
    var isAutoSyncEnabled: Boolean
        get() = preferences.getBoolean("auto_sync_enabled", true)
        set(value) = preferences.edit().putBoolean("auto_sync_enabled", value).apply()
    
    var syncFrequency: Int
        get() = preferences.getInt("sync_frequency", 6) // hours
        set(value) = preferences.edit().putInt("sync_frequency", value).apply()
    
    var lastSyncTime: Long
        get() = preferences.getLong("last_sync_time", 0)
        set(value) = preferences.edit().putLong("last_sync_time", value).apply()
    
    var wifiOnlySync: Boolean
        get() = preferences.getBoolean("wifi_only_sync", false)
        set(value) = preferences.edit().putBoolean("wifi_only_sync", value).apply()
}
