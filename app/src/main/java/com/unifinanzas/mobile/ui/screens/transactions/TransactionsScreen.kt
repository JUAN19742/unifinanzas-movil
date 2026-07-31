package com.unifinanzas.mobile.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unifinanzas.mobile.data.remote.dto.TransactionResponse
import com.unifinanzas.mobile.di.GenericViewModelFactory
import com.unifinanzas.mobile.ui.components.TransactionRow
import com.unifinanzas.mobile.ui.components.UniFinanzasTopBar
import com.unifinanzas.mobile.ui.theme.AccentMint
import com.unifinanzas.mobile.ui.theme.ExpenseCoral

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(viewModelFactory: GenericViewModelFactory<TransactionsViewModel>) {
    val viewModel: TransactionsViewModel = viewModel(factory = viewModelFactory)
    val state = viewModel.uiState

    var showDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionResponse?>(null) }
    var pendingDelete by remember { mutableStateOf<TransactionResponse?>(null) }

    Scaffold(
        topBar = { UniFinanzasTopBar(title = "Transacciones") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransaction = null
                    showDialog = true
                },
                containerColor = AccentMint
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva transacción", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (!state.isLoading && state.allTransactions.isNotEmpty()) {
                FilterRow(
                    categories = state.availableCategories,
                    selectedCategory = state.categoryFilter,
                    onCategorySelected = viewModel::setCategoryFilter,
                    selectedPeriod = state.periodFilter,
                    onPeriodSelected = viewModel::setPeriodFilter
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                val filtered = state.filteredTransactions
                when {
                    state.isLoading -> CircularProgressIndicator(
                        color = AccentMint,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    state.allTransactions.isEmpty() -> Text(
                        "Todavía no registras transacciones.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                    filtered.isEmpty() -> Text(
                        "Ninguna transacción coincide con este filtro.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                    else -> LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        items(filtered, key = { it.id }) { transaction ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TransactionRow(
                                    transaction = transaction,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        editingTransaction = transaction
                                        showDialog = true
                                    }
                                )
                                if (state.deletingId == transaction.id) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.padding(12.dp).size(20.dp),
                                        color = ExpenseCoral,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    IconButton(onClick = { pendingDelete = transaction }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = ExpenseCoral)
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddTransactionSheet(
            existingTransaction = editingTransaction,
            isSaving = state.isSaving,
            onDismiss = { showDialog = false },
            onSave = { category, type, amount, date, description ->
                val current = editingTransaction
                if (current == null) {
                    viewModel.createTransaction(category, type, amount, date, description) { success, _ ->
                        if (success) showDialog = false
                    }
                } else {
                    viewModel.updateTransaction(current.id, category, type, amount, date, description) { success, _ ->
                        if (success) showDialog = false
                    }
                }
            }
        )
    }

    pendingDelete?.let { transaction ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("¿Eliminar esta transacción?") },
            text = { Text("\"${transaction.category}\" por ${transaction.amount} no se podrá deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTransaction(transaction.id)
                    pendingDelete = null
                }) {
                    Text("Eliminar", color = ExpenseCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterRow(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    selectedPeriod: PeriodFilter,
    onPeriodSelected: (PeriodFilter) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { option ->
                FilterChip(
                    selected = selectedCategory == option,
                    onClick = { onCategorySelected(option) },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentMint.copy(alpha = 0.25f))
                )
            }
        }
        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PeriodFilter.entries) { option ->
                FilterChip(
                    selected = selectedPeriod == option,
                    onClick = { onPeriodSelected(option) },
                    label = { Text(option.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentMint.copy(alpha = 0.25f))
                )
            }
        }
    }
}
