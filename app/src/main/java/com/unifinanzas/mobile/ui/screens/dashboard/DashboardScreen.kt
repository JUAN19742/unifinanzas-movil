package com.unifinanzas.mobile.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unifinanzas.mobile.di.GenericViewModelFactory
import com.unifinanzas.mobile.ui.components.GoalCard
import com.unifinanzas.mobile.ui.components.StatCard
import com.unifinanzas.mobile.ui.components.UniFinanzasTopBar
import com.unifinanzas.mobile.ui.theme.AccentMint
import com.unifinanzas.mobile.ui.theme.ExpenseCoral
import com.unifinanzas.mobile.ui.theme.IncomeGreen
import com.unifinanzas.mobile.util.toCurrencyString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModelFactory: GenericViewModelFactory<DashboardViewModel>,
    onGoalClick: (Long) -> Unit,
    onLogout: () -> Unit
) {
    val viewModel: DashboardViewModel = viewModel(factory = viewModelFactory)
    val state = viewModel.uiState

    Scaffold(
        topBar = {
            UniFinanzasTopBar(title = "Hola, ${state.userName}") {
                IconButton(onClick = { viewModel.load() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión")
                }
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentMint)
            }
            return@Scaffold
        }

        val balance = state.totalIncome.subtract(state.totalExpense)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))
                StatCard(label = "Balance", value = balance.toCurrencyString(), accentColor = AccentMint)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label = "Ingresos",
                        value = state.totalIncome.toCurrencyString(),
                        accentColor = IncomeGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Gastos",
                        value = state.totalExpense.toCurrencyString(),
                        accentColor = ExpenseCoral,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text("Metas activas", style = MaterialTheme.typography.titleLarge)
            }

            if (state.activeGoals.isEmpty()) {
                item {
                    Text(
                        "Todavía no tienes metas activas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(state.activeGoals, key = { it.id }) { goal ->
                    GoalCard(goal = goal, onClick = { onGoalClick(goal.id) })
                }
            }

            state.errorMessage?.let { message ->
                item {
                    Text(message, color = ExpenseCoral, style = MaterialTheme.typography.bodyMedium)
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
