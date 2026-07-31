package com.unifinanzas.mobile.ui.screens.transactions

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unifinanzas.mobile.data.remote.dto.TransactionRequest
import com.unifinanzas.mobile.data.remote.dto.TransactionResponse
import com.unifinanzas.mobile.data.repository.TransactionRepository
import com.unifinanzas.mobile.util.ApiResult
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate

enum class PeriodFilter(val label: String) {
    ALL("Todo"),
    THIS_MONTH("Este mes"),
    LAST_3_MONTHS("Últimos 3 meses")
}

data class TransactionsUiState(
    val isLoading: Boolean = true,
    val allTransactions: List<TransactionResponse> = emptyList(),
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val deletingId: Long? = null,
    val categoryFilter: String = "Todas",
    val periodFilter: PeriodFilter = PeriodFilter.ALL
) {
    /** Categories actually present right now — the chip row only ever shows real options. */
    val availableCategories: List<String>
        get() = listOf("Todas") + allTransactions.map { it.category }.distinct().sorted()

    val filteredTransactions: List<TransactionResponse>
        get() {
            val byCategory = if (categoryFilter == "Todas") allTransactions
                else allTransactions.filter { it.category == categoryFilter }

            val cutoff = when (periodFilter) {
                PeriodFilter.ALL -> null
                PeriodFilter.THIS_MONTH -> LocalDate.now().withDayOfMonth(1)
                PeriodFilter.LAST_3_MONTHS -> LocalDate.now().minusMonths(3)
            }
            val byPeriod = if (cutoff == null) byCategory
                else byCategory.filter { LocalDate.parse(it.date) >= cutoff }

            return byPeriod.sortedByDescending { it.date }
        }
}

class TransactionsViewModel(private val repository: TransactionRepository) : ViewModel() {

    var uiState by mutableStateOf(TransactionsUiState())
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            when (val result = repository.list()) {
                is ApiResult.Success -> uiState = uiState.copy(isLoading = false, allTransactions = result.data)
                is ApiResult.Error -> uiState = uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun setCategoryFilter(category: String) {
        uiState = uiState.copy(categoryFilter = category)
    }

    fun setPeriodFilter(period: PeriodFilter) {
        uiState = uiState.copy(periodFilter = period)
    }

    fun createTransaction(
        category: String,
        type: String,
        amount: BigDecimal,
        date: String,
        description: String?,
        onDone: (success: Boolean, error: String?) -> Unit
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true)
            val result = repository.create(TransactionRequest(category, type, amount, date, description))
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

    fun updateTransaction(
        id: Long,
        category: String,
        type: String,
        amount: BigDecimal,
        date: String,
        description: String?,
        onDone: (success: Boolean, error: String?) -> Unit
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true)
            val result = repository.update(id, TransactionRequest(category, type, amount, date, description))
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

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            uiState = uiState.copy(deletingId = id)
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> load()
                is ApiResult.Error -> uiState = uiState.copy(errorMessage = result.message)
            }
            uiState = uiState.copy(deletingId = null)
        }
    }
}
