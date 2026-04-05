package com.example.personalfinancecompanionmobileapp.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalfinancecompanionmobileapp.ui.state.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Base ViewModel class that provides common functionality for all ViewModels
 */
abstract class BaseViewModel : ViewModel() {
    
    // Event handler for one-time events
    protected val _events = EventHandler<UiEvent>()
    val events: StateFlow<UiEvent?> = _events.event
    
    // Loading state
    protected val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // Error state
    protected val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // Refresh state
    protected val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()
    
    /**
     * Execute a block with loading state management
     */
    protected fun executeWithLoading(
        loadingMessage: String = "Loading...",
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                block()
            } catch (e: Exception) {
                handleError(e)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Execute a block with refresh state management
     */
    protected fun executeWithRefresh(
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                block()
            } catch (e: Exception) {
                handleError(e)
            } finally {
                _isRefreshing.value = false
            }
        }
    }
    
    /**
     * Handle errors consistently across all ViewModels
     */
    protected fun handleError(exception: Throwable) {
        val message = when (exception) {
            is java.net.UnknownHostException -> "No internet connection"
            is java.net.SocketTimeoutException -> "Connection timeout"
            is java.io.IOException -> "Network error"
            else -> exception.message ?: "An error occurred"
        }
        _errorMessage.value = message
        _events.sendEvent(UiEvent.ShowError(message))
    }
    
    /**
     * Clear error state
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Show a snackbar message
     */
    protected fun showSnackbar(message: String) {
        _events.sendEvent(UiEvent.ShowSnackbar(message))
    }
    
    /**
     * Navigate to a route
     */
    protected fun navigate(route: String) {
        _events.sendEvent(UiEvent.Navigate(route))
    }
    
    /**
     * Navigate back
     */
    protected fun navigateBack() {
        _events.sendEvent(UiEvent.NavigateBack)
    }
}

/**
 * UI events that can be emitted from ViewModels
 */
sealed class UiEvent {
    data class ShowError(val message: String) : UiEvent()
    data class ShowSnackbar(val message: String) : UiEvent()
    data class Navigate(val route: String) : UiEvent()
    object NavigateBack : UiEvent()
    object Refresh : UiEvent()
    data class ShowDialog(val dialog: DialogType) : UiEvent()
    object DismissDialog : UiEvent()
}

/**
 * Dialog types that can be shown
 */
sealed class DialogType {
    object AddTransaction : DialogType()
    object AddBudget : DialogType()
    object AddChallenge : DialogType()
    object ConfirmDelete : DialogType()
    data class ConfirmAction(val title: String, val message: String) : DialogType()
}

/**
 * Base ViewModel for list screens
 */
abstract class BaseListViewModel<T> : BaseViewModel() {
    
    // List state
    protected val _listState = MutableStateFlow(ListState<T>())
    val listState: StateFlow<ListState<T>> = _listState.asStateFlow()
    
    // Search query
    protected val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    /**
     * Load initial data
     */
    abstract fun loadData()
    
    /**
     * Refresh data
     */
    fun refresh() {
        executeWithRefresh {
            loadData()
        }
    }
    
    /**
     * Search items
     */
    fun search(query: String) {
        _searchQuery.value = query
        // Subclasses should implement actual search logic
    }
    
    /**
     * Clear search
     */
    fun clearSearch() {
        _searchQuery.value = ""
    }
    
    /**
     * Load more items (for pagination)
     */
    fun loadMore() {
        if (!_listState.value.hasReachedEnd && !_listState.value.isLoading) {
            viewModelScope.launch {
                _listState.update { it.copy(isLoading = true) }
                try {
                    loadMoreItems()
                } catch (e: Exception) {
                    handleError(e)
                } finally {
                    _listState.update { it.copy(isLoading = false) }
                }
            }
        }
    }
    
    /**
     * Subclasses should implement this for pagination
     */
    protected open suspend fun loadMoreItems() {
        // Default implementation does nothing
    }
}

/**
 * Base ViewModel for form screens
 */
abstract class BaseFormViewModel<T> : BaseViewModel() {
    
    // Form state
    protected val _formState = MutableStateFlow(FormState(value = getInitialValue()))
    val formState: StateFlow<FormState<T>> = _formState.asStateFlow()
    
    // Validation state
    protected val _validationState = MutableStateFlow(ValidationState())
    val validationState: StateFlow<ValidationState> = _validationState.asStateFlow()
    
    // Submit state
    protected val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()
    
    /**
     * Update form value
     */
    protected fun updateFormValue(value: T) {
        _formState.update { it.copy(value = value, isDirty = true) }
        validateForm()
    }
    
    /**
     * Validate form - subclasses should implement
     */
    protected abstract fun validateForm()
    
    /**
     * Submit form
     */
    fun submit() {
        validateForm()
        
        if (_validationState.value.isValid) {
            viewModelScope.launch {
                _isSubmitting.value = true
                try {
                    submitForm()
                    _events.sendEvent(UiEvent.NavigateBack)
                } catch (e: Exception) {
                    handleError(e)
                } finally {
                    _isSubmitting.value = false
                }
            }
        } else {
            showSnackbar("Please fix the errors before submitting")
        }
    }
    
    /**
     * Subclasses should implement actual submission logic
     */
    protected abstract suspend fun submitForm()
    
    /**
     * Reset form
     */
    fun resetForm() {
        _formState.update { it.copy(value = getInitialValue(), isDirty = false) }
        _validationState.value = ValidationState()
    }
    
    /**
     * Get initial form value - subclasses should implement
     */
    protected abstract fun getInitialValue(): T
}

/**
 * State holder for managing complex UI states
 */
class UiStateManager<T>(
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
 * Utility functions for ViewModels
 */
object ViewModelUtils {
    
    /**
     * Combine multiple StateFlows into a single StateFlow
     */
    fun <T1, T2, R> combine(
        flow1: StateFlow<T1>,
        flow2: StateFlow<T2>,
        transform: (T1, T2) -> R
    ): StateFlow<R> {
        return flow1.combine(flow2) { a, b -> transform(a, b) }
            .stateIn(
                scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default),
                started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
                initialValue = transform(flow1.value, flow2.value)
            )
    }
    
    /**
     * Debounce a StateFlow
     */
    fun <T> debounce(
        flow: StateFlow<T>,
        timeoutMs: Long = 300
    ): StateFlow<T> {
        return flow
            .debounce(timeoutMs)
            .stateIn(
                scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default),
                started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
                initialValue = flow.value
            )
    }
}
