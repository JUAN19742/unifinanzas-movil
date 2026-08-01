package com.unifinanzas.mobile.ui.screens.goals

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unifinanzas.mobile.data.remote.dto.ContributionRequest
import com.unifinanzas.mobile.data.remote.dto.ContributionResponse
import com.unifinanzas.mobile.data.remote.dto.GoalRequest
import com.unifinanzas.mobile.data.remote.dto.GoalResponse
import com.unifinanzas.mobile.data.remote.dto.TransactionResponse
import com.unifinanzas.mobile.data.repository.GoalRepository
import com.unifinanzas.mobile.data.repository.TransactionRepository
import com.unifinanzas.mobile.util.ApiResult
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class GoalDetailUiState(
    val isLoading: Boolean = true,
    val goal: GoalResponse? = null,
    val contributions: List<ContributionResponse> = emptyList(),
    val availableIncomeTransactions: List<TransactionResponse> = emptyList(),
    val errorMessage: String? = null,
    val isContributing: Boolean = false,
    val isUpdating: Boolean = false
)

class GoalDetailViewModel(
    private val goalId: Long,
    private val goalRepository: GoalRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    var uiState by mutableStateOf(GoalDetailUiState())
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            // The backend has no "get one goal" endpoint on purpose (keeps
            // the API surface small) — we just find it in the full list.
            val goalsResult = goalRepository.list()
            val contributionsResult = goalRepository.listContributions(goalId)
            val transactionsResult = transactionRepository.list()

            val goal = (goalsResult as? ApiResult.Success)?.data?.find { it.id == goalId }
            val contributions = (contributionsResult as? ApiResult.Success)?.data ?: emptyList()
            val incomeTransactions = (transactionsResult as? ApiResult.Success)?.data
                ?.filter { it.type == "INCOME" } ?: emptyList()

            val error = (goalsResult as? ApiResult.Error)?.message
                ?: (contributionsResult as? ApiResult.Error)?.message

            uiState = uiState.copy(
                isLoading = false,
                goal = goal,
                contributions = contributions,
                availableIncomeTransactions = incomeTransactions,
                errorMessage = error
            )
        }
    }

    fun contribute(transactionId: Long, amount: BigDecimal, onDone: (success: Boolean, error: String?) -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(isContributing = true)
            val result = goalRepository.contribute(goalId, ContributionRequest(transactionId, amount))
            uiState = uiState.copy(isContributing = false)
            when (result) {
                is ApiResult.Success -> {
                    load()
                    onDone(true, null)
                }
                is ApiResult.Error -> onDone(false, result.message)
            }
        }
    }

    fun updateGoal(
        name: String,
        goalType: String,
        targetAmount: BigDecimal,
        targetDate: String,
        onDone: (success: Boolean, error: String?) -> Unit
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isUpdating = true)
            val result = goalRepository.update(goalId, GoalRequest(name, goalType, targetAmount, targetDate))
            uiState = uiState.copy(isUpdating = false)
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
