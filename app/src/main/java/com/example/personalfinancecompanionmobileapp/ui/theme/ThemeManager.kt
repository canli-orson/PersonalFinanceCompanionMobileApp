package com.example.personalfinancecompanionmobileapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.example.personalfinancecompanionmobileapp.ui.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeManager @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    fun themeModeFlow(): Flow<ThemeMode> = settingsRepository.getThemeMode()

    suspend fun setThemeMode(themeMode: ThemeMode) {
        settingsRepository.setThemeMode(themeMode)
    }
}

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

@Composable
fun PersonalFinanceTheme(
    themeManager: ThemeManager,
    content: @Composable () -> Unit
) {
    val themeMode by themeManager.themeModeFlow().collectAsState(initial = ThemeMode.SYSTEM)
    val systemInDarkTheme = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemInDarkTheme
    }
    
    val colorScheme = when (themeMode) {
        ThemeMode.LIGHT -> LightColorScheme
        ThemeMode.DARK -> DarkColorScheme
        ThemeMode.SYSTEM -> if (systemInDarkTheme) DarkColorScheme else LightColorScheme
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
    
    // Set system UI appearance
    val context = LocalContext.current
    SideEffect {
        val window = (context as? Activity)?.window
        window?.let {
            WindowCompat.getInsetsController(it, it.decorView)?.isAppearanceLightStatusBars = !isDarkTheme
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.navigationBarColor = colorScheme.surface.toArgb()
                WindowCompat.getInsetsController(it, it.decorView)?.isAppearanceLightNavigationBars = !isDarkTheme
            }
        }
    }
}

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3F2FD),
    onPrimaryContainer = Color(0xFF0D47A1),
    
    secondary = Color(0xFF535E70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E3F7),
    onSecondaryContainer = Color(0xFF101C2B),
    
    tertiary = Color(0xFF6B5778),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF2DAFF),
    onTertiaryContainer = Color(0xFF251431),
    
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    
    background = Color(0xFFFDFBFF),
    onBackground = Color(0xFF1A1B1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1B1E),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF313033),
    inverseOnSurface = Color(0xFFF4EFF4)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFC1E7FF),
    
    secondary = Color(0xFFBBC3DB),
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F7),
    
    tertiary = Color(0xFFE0BBD),
    onTertiary = Color(0xFF3B292A),
    tertiaryContainer = Color(0xFF533F41),
    onTertiaryContainer = Color(0xFFFFD9F4),
    
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    
    background = Color(0xFF1A1B1E),
    onBackground = Color(0xFFE3E2E6),
    surface = Color(0xFF1A1B1E),
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE3E2E6),
    inverseOnSurface = Color(0xFF1A1B1E)
)

// Extended colors for financial app
object FinanceColors {
    // Income colors
    val IncomeGreen = Color(0xFF4CAF50)
    val IncomeGreenLight = Color(0xFF81C784)
    val IncomeGreenDark = Color(0xFF388E3C)
    
    // Expense colors
    val ExpenseRed = Color(0xFFF44336)
    val ExpenseRedLight = Color(0xFFE57373)
    val ExpenseRedDark = Color(0xFFD32F2F)
    
    // Savings colors
    val SavingsBlue = Color(0xFF2196F3)
    val SavingsBlueLight = Color(0xFF64B5F6)
    val SavingsBlueDark = Color(0xFF1976D2)
    
    // Warning colors
    val WarningOrange = Color(0xFFFF9800)
    val WarningOrangeLight = Color(0xFFFFB74D)
    val WarningOrangeDark = Color(0xFFF57C00)
    
    // Success colors
    val SuccessGreen = Color(0xFF4CAF50)
    val SuccessGreenLight = Color(0xFF81C784)
    val SuccessGreenDark = Color(0xFF388E3C)
    
    // Neutral colors
    val NeutralGray = Color(0xFF9E9E9E)
    val NeutralGrayLight = Color(0xFFBDBDBD)
    val NeutralGrayDark = Color(0xFF616161)
    
    // Chart colors
    val ChartColors = listOf(
        Color(0xFF1976D2), // Blue
        Color(0xFF4CAF50), // Green
        Color(0xFFFF9800), // Orange
        Color(0xFF9C27B0), // Purple
        Color(0xFFF44336), // Red
        Color(0xFF00BCD4), // Cyan
        Color(0xFF795548), // Brown
        Color(0xFF607D8B)  // Blue Grey
    )
}

// Utility functions for theme
object ThemeUtils {
    fun getColorForAmount(amount: Double, isDarkTheme: Boolean): Color {
        return if (amount >= 0) {
            if (isDarkTheme) FinanceColors.IncomeGreenDark else FinanceColors.IncomeGreen
        } else {
            if (isDarkTheme) FinanceColors.ExpenseRedDark else FinanceColors.ExpenseRed
        }
    }
    
    fun getProgressColor(progress: Float): Color {
        return when {
            progress >= 1.0f -> FinanceColors.SuccessGreen
            progress >= 0.75f -> FinanceColors.IncomeGreen
            progress >= 0.5f -> FinanceColors.WarningOrange
            progress >= 0.25f -> FinanceColors.ExpenseRed
            else -> FinanceColors.NeutralGray
        }
    }
    
    fun getChartColor(index: Int): Color {
        return FinanceColors.ChartColors[index % FinanceColors.ChartColors.size]
    }
}
