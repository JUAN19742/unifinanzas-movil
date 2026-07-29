package com.unifinanzas.mobile.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.unifinanzas.mobile.data.remote.dto.GoalResponse
import com.unifinanzas.mobile.ui.theme.AccentMint
import com.unifinanzas.mobile.ui.theme.IncomeGreen
import com.unifinanzas.mobile.util.goalTypeLabel
import com.unifinanzas.mobile.util.toCurrencyString

@Composable
fun GoalCard(goal: GoalResponse, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val completed = goal.status == "COMPLETED"
    val progress = if (goal.targetAmount.signum() == 0) 0f
        else (goal.currentAmount.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(goal.name, style = MaterialTheme.typography.titleMedium)
                Surface(
                    color = (if (completed) IncomeGreen else AccentMint).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (completed) "Cumplida" else goalTypeLabel(goal.goalType),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (completed) IncomeGreen else AccentMint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                color = if (completed) IncomeGreen else AccentMint,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${goal.currentAmount.toCurrencyString()} de ${goal.targetAmount.toCurrencyString()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!completed) {
                    Text(
                        "Faltan ${goal.remainingAmount.toCurrencyString()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
