package com.unifinanzas.mobile.ui.screens.goals

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unifinanzas.mobile.data.remote.dto.GoalRequest
import com.unifinanzas.mobile.data.remote.dto.GoalResponse
import com.unifinanzas.mobile.data.repository.GoalRepository
import com.unifinanzas.mobile.util.ApiResult
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class GoalsUiState(
    val isLoading: Boolean = true,
    val goals: List<GoalResponse> = emptyList(),
    val errorMessage: String? = null,
    val isSaving: Boolean = false
)

class GoalsViewModel(private val repository: GoalRepository) : ViewModel() {

    var uiState by mutableStateOf(GoalsUiState())
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            when (val result = repository.list()) {
                is ApiResult.Success -> uiState = uiState.copy(isLoading = false, goals = result.data)
                is ApiResult.Error -> uiState = uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun createGoal(
        name: String,
        goalType: String,
        targetAmount: BigDecimal,
        targetDate: String,
        onDone: (success: Boolean, error: String?) -> Unit
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true)
            val result = repository.create(GoalRequest(name, goalType, targetAmount, targetDate))
            uiState = uiState.copy(isSaving = false)
            when (result) {
                is ApiResult.Success -> {
                    load()
                    onDone(true, null)
                }
                is ApiResult.Error -> onDone(false, result.message)
            }
        }
    }
}
