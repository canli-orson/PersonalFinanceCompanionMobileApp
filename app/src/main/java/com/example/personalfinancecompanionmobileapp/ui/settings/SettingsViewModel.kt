package com.example.personalfinancecompanionmobileapp.ui.settings

import android.content.Context
import android.content.Intent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.data.sync.DataSyncManager
import com.example.personalfinancecompanionmobileapp.ui.base.BaseViewModel
import com.example.personalfinancecompanionmobileapp.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataSyncManager: DataSyncManager,
    private val settingsRepository: SettingsRepository
) : BaseViewModel() {

    private val _settingsState = MutableStateFlow(SettingsState())
    val settingsState: StateFlow<SettingsState> = _settingsState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            settingsRepository.getSettings().collect { settings ->
                _settingsState.value = settings
            }
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(themeMode)
            _settingsState.update { it.copy(themeMode = themeMode) }
        }
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch {
            settingsRepository.setCurrency(currency)
            _settingsState.update { it.copy(currency = currency) }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
            _settingsState.update { it.copy(notificationsEnabled = enabled) }
        }
    }

    fun setBudgetAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBudgetAlertsEnabled(enabled)
            _settingsState.update { it.copy(budgetAlertsEnabled = enabled) }
        }
    }

    fun setChallengeRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setChallengeRemindersEnabled(enabled)
            _settingsState.update { it.copy(challengeRemindersEnabled = enabled) }
        }
    }

    fun enableBiometric(context: Context) {
        val biometricManager = BiometricManager.from(context)

        if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) !=
            BiometricManager.BIOMETRIC_SUCCESS
        ) {
            showSnackbar("Biometric authentication not available on this device")
            return
        }

        val activity = context as? FragmentActivity
        if (activity == null) {
            showSnackbar("Biometric setup requires an activity")
            return
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Authentication")
            .setSubtitle("Enable biometric lock to secure your financial data")
            .setNegativeButtonText("Cancel")
            .build()

        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    viewModelScope.launch {
                        settingsRepository.setBiometricEnabled(true)
                        _settingsState.update { it.copy(biometricEnabled = true) }
                        showSnackbar("Biometric authentication enabled")
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    showSnackbar("Biometric authentication failed: $errString")
                }

                override fun onAuthenticationFailed() {
                    showSnackbar("Biometric authentication failed")
                }
            }
        )
        biometricPrompt.authenticate(promptInfo)
    }

    fun disableBiometric() {
        viewModelScope.launch {
            settingsRepository.setBiometricEnabled(false)
            _settingsState.update { it.copy(biometricEnabled = false) }
            showSnackbar("Biometric authentication disabled")
        }
    }

    fun exportData(context: Context) {
        viewModelScope.launch {
            try {
                val csvData = generateCSVData()
                val file = createCSVFile(context, csvData)
                shareCSVFile(context, file)
                showSnackbar("Data exported successfully")
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            try {
                // Clear app cache
                // In a real app, you'd clear Room cache, Glide cache, etc.
                settingsRepository.clearCache()
                showSnackbar("Cache cleared successfully")
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    fun syncData() {
        viewModelScope.launch {
            try {
                dataSyncManager.startImmediateSync()
                showSnackbar("Sync started")
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    private suspend fun generateCSVData(): String {
        val csvHeader = "Date,Description,Amount,Type,Category,Note\n"
        val csvData = StringBuilder(csvHeader)
        
        // In a real app, you'd fetch actual data from repositories
        val mockData = listOf(
            "${SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())},Coffee,5.00,Expense,Food,Morning coffee",
            "${SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date())},Salary,3000.00,Income,Salary,Monthly salary"
        )
        
        mockData.forEach { row ->
            csvData.append("$row\n")
        }
        
        return csvData.toString()
    }

    private fun createCSVFile(context: Context, csvData: String): File {
        val fileName = "personal_finance_data_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.csv"
        val file = File(context.cacheDir, fileName)
        
        FileOutputStream(file).use { output ->
            output.write(csvData.toByteArray())
        }
        
        return file
    }

    private fun shareCSVFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Personal Finance Data Export")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(shareIntent, "Share Financial Data")
        )
    }
}

data class SettingsState(
    val userName: String = "John Doe",
    val userEmail: String = "john.doe@example.com",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currency: String = "USD",
    val notificationsEnabled: Boolean = true,
    val budgetAlertsEnabled: Boolean = true,
    val challengeRemindersEnabled: Boolean = true,
    val biometricEnabled: Boolean = false,
    val lastSyncTime: Long = 0L
)
