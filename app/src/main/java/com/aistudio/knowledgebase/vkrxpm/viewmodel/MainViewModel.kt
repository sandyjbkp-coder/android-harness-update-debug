package com.aistudio.knowledgebase.vkrxpm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.knowledgebase.vkrxpm.data.error.ErrorHandler
import com.aistudio.knowledgebase.vkrxpm.data.model.SampleResponse
import com.aistudio.knowledgebase.vkrxpm.data.repository.SampleRepository
import com.aistudio.knowledgebase.vkrxpm.data.repository.SampleRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the main screen.
 * Manages UI state and coordinates with the repository.
 */
class MainViewModel(
    private val repository: SampleRepository = SampleRepositoryImpl()
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /**
     * Fetches sample data from the repository.
     * Updates UI state through loading, success, or error states.
     */
    fun fetchSampleData() {
        _uiState.value = UiState.Loading

        viewModelScope.launch {
            repository.getSampleData().collect { result ->
                when (result) {
                    is SampleRepository.Result.Success -> {
                        _uiState.value = UiState.Success(result.data)
                    }
                    is SampleRepository.Result.Error -> {
                        val userMessage = ErrorHandler.getUserMessage(result.exception)
                        val isRetryable = ErrorHandler.isRetryable(result.exception)
                        _uiState.value = UiState.Error(userMessage, isRetryable)
                    }
                }
            }
        }
    }

    /**
     * Fetches alternative sample data for testing.
     */
    fun fetchSampleDataAlt() {
        _uiState.value = UiState.Loading

        viewModelScope.launch {
            repository.getSampleDataAlt().collect { result ->
                when (result) {
                    is SampleRepository.Result.Success -> {
                        _uiState.value = UiState.Success(result.data)
                    }
                    is SampleRepository.Result.Error -> {
                        val userMessage = ErrorHandler.getUserMessage(result.exception)
                        val isRetryable = ErrorHandler.isRetryable(result.exception)
                        _uiState.value = UiState.Error(userMessage, isRetryable)
                    }
                }
            }
        }
    }

    /**
     * Resets UI state to idle.
     */
    fun reset() {
        _uiState.value = UiState.Idle
    }
}

/**
 * Sealed interface representing all possible UI states.
 */
sealed interface UiState {
    data class Success(val data: SampleResponse) : UiState
    object Loading : UiState
    data class Error(
        val message: String,
        val isRetryable: Boolean = true
    ) : UiState
    object Idle : UiState
}
