package com.unifinanzas.mobile.ui.screens.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.unifinanzas.mobile.ui.components.GoalCard
import com.unifinanzas.mobile.ui.components.UniFinanzasTopBar
import com.unifinanzas.mobile.ui.theme.AccentMint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    viewModelFactory: GenericViewModelFactory<GoalsViewModel>,
    onGoalClick: (Long) -> Unit
) {
    val viewModel: GoalsViewModel = viewModel(factory = viewModelFactory)
    val state = viewModel.uiState

    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { UniFinanzasTopBar(title = "Metas de ahorro") },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = AccentMint) {
                Icon(Icons.Default.Add, contentDescription = "Nueva meta", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> CircularProgressIndicator(color = AccentMint, modifier = Modifier.align(Alignment.Center))
                state.goals.isEmpty() -> Text(
                    "Todavía no tienes metas. Crea la primera con el botón +.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
                else -> LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(Modifier.padding(top = 4.dp)) }
                    items(state.goals, key = { it.id }) { goal ->
                        GoalCard(goal = goal, onClick = { onGoalClick(goal.id) })
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddGoalSheet(
            isSaving = state.isSaving,
            onDismiss = { showDialog = false },
            onSave = { name, goalType, targetAmount, targetDate ->
                viewModel.createGoal(name, goalType, targetAmount, targetDate) { success, _ ->
                    if (success) showDialog = false
                }
            }
        )
    }
}
