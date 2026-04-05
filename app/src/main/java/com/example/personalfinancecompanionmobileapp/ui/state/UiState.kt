package com.example.personalfinancecompanionmobileapp.ui.state

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Base UI State class that represents the state of any UI component
 */
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val exception: Throwable? = null) : UiState<Nothing>()
}

/**
 * Action types for UI state management
 */
sealed class UiAction {
    object Refresh : UiAction()
    object Retry : UiAction()
    object ClearError : UiAction()
    data class ShowError(val message: String) : UiAction()
}

/**
 * ViewState for managing complex UI states with multiple properties
 */
data class ViewState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRefreshing: Boolean = false,
    val isEmpty: Boolean = false
) {
    val hasError: Boolean get() = errorMessage != null
    val isContentVisible: Boolean get() = !isLoading && !hasError && !isEmpty
}

/**
 * Form State for managing form inputs and validation
 */
data class FormState<T>(
    val value: T,
    val isValid: Boolean = true,
    val errorMessage: String? = null,
    val isDirty: Boolean = false
) {
    val hasError: Boolean get() = !isValid || errorMessage != null
}

/**
 * List State for managing lists with loading, error, and empty states
 */
data class ListState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val hasReachedEnd: Boolean = false,
    val page: Int = 1
) {
    val isEmpty: Boolean get() = items.isEmpty() && !isLoading
    val hasError: Boolean get() = errorMessage != null
    val isContentVisible: Boolean get() = !isLoading && !hasError && !isEmpty
}

/**
 * Navigation State for managing app navigation
 */
data class NavigationState(
    val currentRoute: String = "dashboard",
    val canNavigateBack: Boolean = false,
    val isBottomNavVisible: Boolean = true,
    val isFabVisible: Boolean = true
)

/**
 * User Preferences State
 */
data class UserPreferencesState(
    val theme: String = "system", // system, light, dark
    val currency: String = "USD",
    val notificationsEnabled: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val biometricEnabled: Boolean = false
)

/**
 * App State for managing global application state
 */
data class AppState(
    val isInitialized: Boolean = false,
    val hasNetworkConnection: Boolean = true,
    val currentUser: String? = null,
    val isDataSyncing: Boolean = false,
    val lastSyncTime: Long = 0
)

/**
 * Base ViewModel class that provides common state management functionality
 */
abstract class BaseViewModel {
    
    protected fun <T> MutableStateFlow<UiState<T>>.toUiStateFlow(): StateFlow<UiState<T>> = asStateFlow()
    
    protected fun <T> MutableStateFlow<UiState<T>>.setLoading() {
        value = UiState.Loading
    }
    
    protected fun <T> MutableStateFlow<UiState<T>>.setSuccess(data: T) {
        value = UiState.Success(data)
    }
    
    protected fun <T> MutableStateFlow<UiState<T>>.setError(message: String, exception: Throwable? = null) {
        value = UiState.Error(message, exception)
    }
    
    protected fun <T> MutableStateFlow<UiState<T>>.clearError() {
        if (value is UiState.Error) {
            value = UiState.Loading
        }
    }
}

/**
 * State holder for managing multiple related states
 */
class StateHolder<T>(
    initialState: T
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<T> = _state.asStateFlow()
    
    fun updateState(newState: T) {
        _state.value = newState
    }
    
    fun updateState(update: (T) -> T) {
        _state.value = update(_state.value)
    }
    
    fun getCurrentState(): T = _state.value
}

/**
 * Event handler for one-time events
 */
class EventHandler<T> {
    private val _event = MutableStateFlow<T?>(null)
    val event: StateFlow<T?> = _event.asStateFlow()
    
    fun sendEvent(event: T) {
        _event.value = event
    }
    
    fun consumeEvent(): T? {
        val currentEvent = _event.value
        _event.value = null
        return currentEvent
    }
}

/**
 * Validation state for form fields
 */
data class ValidationState(
    val isValid: Boolean = true,
    val errorMessage: String? = null,
    val rules: List<ValidationRule> = emptyList()
)

/**
 * Validation rule for form validation
 */
data class ValidationRule(
    val name: String,
    val validator: (String) -> Boolean,
    val errorMessage: String
)

/**
 * Common validation rules
 */
object ValidationRules {
    val required = ValidationRule(
        name = "required",
        validator = { it.isNotBlank() },
        errorMessage = "This field is required"
    )
    
    val email = ValidationRule(
        name = "email",
        validator = { it.contains("@") && it.contains(".") },
        errorMessage = "Please enter a valid email"
    )
    
    val numeric = ValidationRule(
        name = "numeric",
        validator = { it.toDoubleOrNull() != null },
        errorMessage = "Please enter a valid number"
    )
    
    val positiveNumber = ValidationRule(
        name = "positive",
        validator = { it.toDoubleOrNull()?.let { num -> num > 0 } == true },
        errorMessage = "Please enter a positive number"
    )
    
    val maxLength = ValidationRule(
        name = "maxLength",
        validator = { it.length <= 100 },
        errorMessage = "Maximum 100 characters allowed"
    )
}

/**
 * Utility functions for state management
 */
object StateUtils {
    fun <T> combineStates(
        vararg states: StateFlow<T>,
        transform: (Array<T>) -> T
    ): StateFlow<T> {
        // Implementation would combine multiple StateFlows
        // This is a placeholder for the concept
        throw NotImplementedError("Combine states implementation needed")
    }
    
    fun <T> debounceState(
        stateFlow: StateFlow<T>,
        timeoutMs: Long = 300
    ): StateFlow<T> {
        // Implementation would debounce state updates
        // This is a placeholder for the concept
        throw NotImplementedError("Debounce state implementation needed")
    }
}
