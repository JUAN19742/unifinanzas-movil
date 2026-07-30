package com.unifinanzas.mobile.ui.screens.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unifinanzas.mobile.data.auth.TokenStore
import com.unifinanzas.mobile.data.remote.dto.GoalResponse
import com.unifinanzas.mobile.data.repository.GoalRepository
import com.unifinanzas.mobile.data.repository.TransactionRepository
import com.unifinanzas.mobile.data.repository.UserRepository
import com.unifinanzas.mobile.util.ApiResult
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class DashboardUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val totalIncome: BigDecimal = BigDecimal.ZERO,
    val totalExpense: BigDecimal = BigDecimal.ZERO,
    val activeGoals: List<GoalResponse> = emptyList(),
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val tokenStore: TokenStore,
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {

    var uiState by mutableStateOf(DashboardUiState())
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            val userResult = userRepository.getMyProfile()
            val transactionsResult = transactionRepository.list()
            val goalsResult = goalRepository.list()

            // Prefer the name the person typed on-device (see NameOnboardingScreen) —
            // the backend's own "name" is only a fallback (usually the raw sub anyway).
            val storedName = tokenStore.getDisplayNameOnce()
            val backendName = (userResult as? ApiResult.Success)?.data?.name
            val userName = storedName ?: backendName ?: "Estudiante"

            val transactions = (transactionsResult as? ApiResult.Success)?.data ?: emptyList()
            val totalIncome = transactions.filter { it.type == "INCOME" }
                .fold(BigDecimal.ZERO) { acc, t -> acc.add(t.amount) }
            val totalExpense = transactions.filter { it.type == "EXPENSE" }
                .fold(BigDecimal.ZERO) { acc, t -> acc.add(t.amount) }

            val goals = (goalsResult as? ApiResult.Success)?.data ?: emptyList()
            val activeGoals = goals.filter { it.status == "ACTIVE" }

            val error = (transactionsResult as? ApiResult.Error)?.message
                ?: (goalsResult as? ApiResult.Error)?.message

            uiState = DashboardUiState(
                isLoading = false,
                userName = userName,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                activeGoals = activeGoals,
                errorMessage = error
            )
        }
    }
}
