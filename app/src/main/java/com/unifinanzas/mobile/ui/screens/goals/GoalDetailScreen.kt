package com.unifinanzas.mobile.ui.screens.goals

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.unifinanzas.mobile.di.GenericViewModelFactory
import com.unifinanzas.mobile.ui.theme.AccentMint
import com.unifinanzas.mobile.ui.theme.ExpenseCoral
import com.unifinanzas.mobile.ui.theme.IncomeGreen
import com.unifinanzas.mobile.util.goalTypeLabel
import com.unifinanzas.mobile.util.toCurrencyString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    viewModelFactory: GenericViewModelFactory<GoalDetailViewModel>,
    onBack: () -> Unit
) {
    val viewModel: GoalDetailViewModel = viewModel(factory = viewModelFactory)
    val state = viewModel.uiState

    var showDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.goal?.name ?: "Meta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (state.goal != null) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar meta")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            val completed = state.goal?.status == "COMPLETED"
            if (!completed) {
                FloatingActionButton(onClick = { showDialog = true }, containerColor = AccentMint) {
                    Icon(Icons.Default.Add, contentDescription = "Aportar", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading || state.goal == null) {
                CircularProgressIndicator(color = AccentMint, modifier = Modifier.align(Alignment.Center))
                return@Box
            }

            val goal = state.goal
            val completed = goal.status == "COMPLETED"
            val progress = if (goal.targetAmount.signum() == 0) 0f
                else (goal.currentAmount.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f)

            LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                item {
                    Spacer(Modifier.height(8.dp))
                    Text(goalTypeLabel(goal.goalType), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (completed) "¡Meta cumplida!" else goal.currentAmount.toCurrencyString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (completed) IncomeGreen else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "de ${goal.targetAmount.toCurrencyString()}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = if (completed) IncomeGreen else AccentMint,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    if (!completed) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Faltan ${goal.remainingAmount.toCurrencyString()}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                    Text("Historial de aportes", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                }

                if (state.contributions.isEmpty()) {
                    item {
                        Text(
                            "Todavía no hay aportes registrados.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                } else {
                    items(state.contributions, key = { it.id }) { contribution ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(contribution.contributedAt.take(10), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "+ ${contribution.amount.toCurrencyString()}",
                                color = IncomeGreen,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (showDialog) {
        ContributeSheet(
            incomeTransactions = state.availableIncomeTransactions,
            isSaving = state.isContributing,
            onDismiss = { showDialog = false },
            onSave = { transactionId, amount ->
                viewModel.contribute(transactionId, amount) { success, _ ->
                    if (success) showDialog = false
                }
            }
        )
    }

    if (showEditDialog && state.goal != null) {
        AddGoalSheet(
            existingGoal = state.goal,
            isSaving = state.isUpdating,
            onDismiss = { showEditDialog = false },
            onSave = { name, goalType, targetAmount, targetDate ->
                viewModel.updateGoal(name, goalType, targetAmount, targetDate) { success, _ ->
                    if (success) showEditDialog = false
                }
            }
        )
    }
}
