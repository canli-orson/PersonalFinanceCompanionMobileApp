package com.example.personalfinancecompanionmobileapp.ui.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.example.personalfinancecompanionmobileapp.MainActivity
import com.example.personalfinancecompanionmobileapp.R
import com.example.personalfinancecompanionmobileapp.data.repository.BudgetRepository
import com.example.personalfinancecompanionmobileapp.data.repository.SavingsChallengeRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val budgetRepository: BudgetRepository,
    private val savingsChallengeRepository: SavingsChallengeRepository
) {
    
    companion object {
        const val BUDGET_ALERT_CHANNEL_ID = "budget_alerts"
        const val CHALLENGE_REMINDER_CHANNEL_ID = "challenge_reminders"
        const val SYNC_CHANNEL_ID = "sync_notifications"
        
        const val BUDGET_ALERT_WORK_NAME = "budget_alert_work"
        const val CHALLENGE_REMINDER_WORK_NAME = "challenge_reminder_work"
    }
    
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        // Budget alerts channel
        val budgetChannel = NotificationChannel(
            BUDGET_ALERT_CHANNEL_ID,
            "Budget Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for budget limits and spending alerts"
            enableVibration(true)
            setShowBadge(true)
        }
        
        // Challenge reminders channel
        val challengeChannel = NotificationChannel(
            CHALLENGE_REMINDER_CHANNEL_ID,
            "Challenge Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily reminders for active savings challenges"
            enableVibration(true)
            setShowBadge(true)
        }
        
        // Sync notifications channel
        val syncChannel = NotificationChannel(
            SYNC_CHANNEL_ID,
            "Data Sync",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Notifications for data synchronization"
            enableVibration(false)
            setShowBadge(false)
        }
        
        notificationManager.createNotificationChannels(listOf(budgetChannel, challengeChannel, syncChannel))
    }
    
    // Budget Alert Notifications
    fun showBudgetAlert(budgetName: String, spentAmount: Double, budgetAmount: Double, percentage: Double) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "budgets")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, BUDGET_ALERT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Budget Alert: $budgetName")
            .setContentText("You've spent ${formatCurrency(spentAmount)} of ${formatCurrency(budgetAmount)} (${String.format("%.1f", percentage)}%)")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Budget Alert: $budgetName\n\nYou've spent ${formatCurrency(spentAmount)} of ${formatCurrency(budgetAmount)}\nRemaining: ${formatCurrency(budgetAmount - spentAmount)}\nPercentage used: ${String.format("%.1f", percentage)}%")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(ContextCompat.getColor(context, R.color.expense_red))
            .build()
        
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    // Challenge Reminder Notifications
    fun showChallengeReminder(challengeTitle: String, daysRemaining: Int, progressPercentage: Float) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "challenges")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHALLENGE_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Challenge Reminder: $challengeTitle")
            .setContentText("Day $daysRemaining - ${String.format("%.1f", progressPercentage * 100)}% complete")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Challenge Reminder: $challengeTitle\n\nDays remaining: $daysRemaining\nProgress: ${String.format("%.1f", progressPercentage * 100)}%\nKeep going to reach your goal!")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(ContextCompat.getColor(context, R.color.savings_blue))
            .build()
        
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    // Sync Notifications
    fun showSyncNotification(message: String) {
        val notification = NotificationCompat.Builder(context, SYNC_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Data Sync")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setColor(ContextCompat.getColor(context, R.color.primary))
            .build()
        
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    // Schedule periodic checks
    fun scheduleBudgetAlertChecks() {
        val budgetAlertRequest = PeriodicWorkRequestBuilder<BudgetAlertWorker>(
            6, // Check every 6 hours
            TimeUnit.HOURS
        ).build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            BUDGET_ALERT_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            budgetAlertRequest
        )
    }
    
    fun scheduleChallengeReminders() {
        val challengeReminderRequest = PeriodicWorkRequestBuilder<ChallengeReminderWorker>(
            1, // Check daily at 9 AM
            TimeUnit.DAYS
        ).build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            CHALLENGE_REMINDER_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            challengeReminderRequest
        )
    }
    
    // Cancel scheduled work
    fun cancelScheduledNotifications() {
        WorkManager.getInstance(context).cancelUniqueWork(BUDGET_ALERT_WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(CHALLENGE_REMINDER_WORK_NAME)
    }
    
    private fun formatCurrency(amount: Double): String {
        val formatter = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US)
        return formatter.format(amount)
    }
}

// Budget Alert Worker
class BudgetAlertWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            // In a real app, you'd inject repositories here
            // For now, we'll just return success
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

// Challenge Reminder Worker
class ChallengeReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            // In a real app, you'd inject repositories here
            // For now, we'll just return success
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
