@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.personalfinancecompanionmobileapp.ui.settings

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.personalfinancecompanionmobileapp.ui.components.PersonalFinanceBottomNavigation
import com.example.personalfinancecompanionmobileapp.ui.components.base.*
import com.example.personalfinancecompanionmobileapp.ui.theme.ThemeMode
import java.util.*

@Composable
fun SettingsScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val settingsState by settingsViewModel.settingsState.collectAsState()
    val context = LocalContext.current
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            PersonalFinanceBottomNavigation(
                currentRoute = "settings",
                onNavigationSelected = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile Section
            SectionHeader(
                title = "Profile",
                subtitle = "Manage your account settings"
            )
            
            BaseCard {
                ProfileSection(
                    userName = settingsState.userName,
                    userEmail = settingsState.userEmail,
                    onProfileClick = { /* Navigate to profile */ }
                )
            }
            
            // Appearance Section
            SectionHeader(
                title = "Appearance",
                subtitle = "Customize app appearance"
            )
            
            BaseCard {
                AppearanceSection(
                    themeMode = settingsState.themeMode,
                    onThemeChanged = settingsViewModel::setThemeMode
                )
            }
            
            // Security Section
            SectionHeader(
                title = "Security",
                subtitle = "Protect your financial data"
            )
            
            BaseCard {
                SecuritySection(
                    biometricEnabled = settingsState.biometricEnabled,
                    onBiometricToggle = { enabled ->
                        if (enabled) {
                            settingsViewModel.enableBiometric(context)
                        } else {
                            settingsViewModel.disableBiometric()
                        }
                    }
                )
            }
            
            // Currency Section
            SectionHeader(
                title = "Currency",
                subtitle = "Set your preferred currency"
            )
            
            BaseCard {
                CurrencySection(
                    selectedCurrency = settingsState.currency,
                    onCurrencyChanged = settingsViewModel::setCurrency
                )
            }
            
            // Notifications Section
            SectionHeader(
                title = "Notifications",
                subtitle = "Manage app notifications"
            )
            
            BaseCard {
                NotificationsSection(
                    notificationsEnabled = settingsState.notificationsEnabled,
                    budgetAlertsEnabled = settingsState.budgetAlertsEnabled,
                    challengeRemindersEnabled = settingsState.challengeRemindersEnabled,
                    onNotificationsToggle = settingsViewModel::setNotificationsEnabled,
                    onBudgetAlertsToggle = settingsViewModel::setBudgetAlertsEnabled,
                    onChallengeRemindersToggle = settingsViewModel::setChallengeRemindersEnabled
                )
            }
            
            // Data Section
            SectionHeader(
                title = "Data Management",
                subtitle = "Export and manage your data"
            )
            
            BaseCard {
                DataSection(
                    onExportData = { settingsViewModel.exportData(context) },
                    onClearCache = settingsViewModel::clearCache,
                    onSyncNow = settingsViewModel::syncData
                )
            }
            
            // About Section
            SectionHeader(
                title = "About",
                subtitle = "App information"
            )
            
            BaseCard {
                AboutSection(
                    appVersion = "1.0.0",
                    onPrivacyPolicy = { /* Open privacy policy */ },
                    onTermsOfService = { /* Open terms */ }
                )
            }
        }
    }
}

@Composable
private fun ProfileSection(
    userName: String,
    userEmail: String,
    onProfileClick: () -> Unit
) {
    BaseListItem(
        title = userName,
        subtitle = userEmail,
        leadingIcon = Icons.Default.Person,
        trailingContent = {
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = "Edit Profile",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        onClick = onProfileClick
    )
}

@Composable
private fun AppearanceSection(
    themeMode: ThemeMode,
    onThemeChanged: (ThemeMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Theme",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        Column(modifier = Modifier.selectableGroup()) {
            ThemeMode.values().forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = themeMode == mode,
                            onClick = { onThemeChanged(mode) }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = themeMode == mode,
                        onClick = null
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = when (mode) {
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                            ThemeMode.SYSTEM -> "System Default"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun SecuritySection(
    biometricEnabled: Boolean,
    onBiometricToggle: (Boolean) -> Unit
) {
    val biometricManager = BiometricManager.from(LocalContext.current)
    val canUseBiometric = remember {
        biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == 
        BiometricManager.BIOMETRIC_SUCCESS
    }
    
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Biometric Lock",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (canUseBiometric) {
                        "Use fingerprint or face recognition to secure your app"
                    } else {
                        "Biometric authentication not available on this device"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Switch(
                checked = biometricEnabled && canUseBiometric,
                onCheckedChange = { if (canUseBiometric) onBiometricToggle(it) },
                enabled = canUseBiometric
            )
        }
    }
}

@Composable
private fun CurrencySection(
    selectedCurrency: String,
    onCurrencyChanged: (String) -> Unit
) {
    val currencies = remember {
        listOf(
            "USD" to "$",
            "EUR" to "€",
            "GBP" to "£",
            "JPY" to "¥",
            "CAD" to "C$",
            "AUD" to "A$",
            "CHF" to "Fr",
            "CNY" to "¥",
            "INR" to "₹"
        )
    }
    
    var expanded by remember { mutableStateOf(false) }
    
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Display Currency",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = selectedCurrency,
                onValueChange = { },
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                currencies.forEach { (code, symbol) ->
                    DropdownMenuItem(
                        text = { 
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("$code ", style = MaterialTheme.typography.bodyMedium)
                                Text(symbol, style = MaterialTheme.typography.bodyMedium)
                            }
                        },
                        onClick = {
                            onCurrencyChanged(code)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsSection(
    notificationsEnabled: Boolean,
    budgetAlertsEnabled: Boolean,
    challengeRemindersEnabled: Boolean,
    onNotificationsToggle: (Boolean) -> Unit,
    onBudgetAlertsToggle: (Boolean) -> Unit,
    onChallengeRemindersToggle: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Main notifications toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Push Notifications",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Receive alerts and reminders",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = notificationsEnabled,
                onCheckedChange = onNotificationsToggle
            )
        }
        
        if (notificationsEnabled) {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            // Budget alerts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Budget Alerts",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Notify when approaching budget limits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = budgetAlertsEnabled,
                    onCheckedChange = onBudgetAlertsToggle
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Challenge reminders
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Challenge Reminders",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Daily reminders for active challenges",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = challengeRemindersEnabled,
                    onCheckedChange = onChallengeRemindersToggle
                )
            }
        }
    }
}

@Composable
private fun DataSection(
    onExportData: () -> Unit,
    onClearCache: () -> Unit,
    onSyncNow: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BaseListItem(
            title = "Export Data",
            subtitle = "Download your financial data as CSV",
            leadingIcon = Icons.Default.Download,
            onClick = onExportData
        )
        
        BaseListItem(
            title = "Clear Cache",
            subtitle = "Remove temporary data to free up space",
            leadingIcon = Icons.Default.Delete,
            onClick = onClearCache
        )
        
        BaseListItem(
            title = "Sync Now",
            subtitle = "Manually sync your data",
            leadingIcon = Icons.Default.Sync,
            onClick = onSyncNow
        )
    }
}

@Composable
private fun AboutSection(
    appVersion: String,
    onPrivacyPolicy: () -> Unit,
    onTermsOfService: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BaseListItem(
            title = "App Version",
            subtitle = appVersion,
            leadingIcon = Icons.Default.Info,
            onClick = null
        )
        
        BaseListItem(
            title = "Privacy Policy",
            subtitle = "Read our privacy policy",
            leadingIcon = Icons.Default.Security,
            onClick = onPrivacyPolicy
        )
        
        BaseListItem(
            title = "Terms of Service",
            subtitle = "Read our terms of service",
            leadingIcon = Icons.Default.Description,
            onClick = onTermsOfService
        )
    }
}
