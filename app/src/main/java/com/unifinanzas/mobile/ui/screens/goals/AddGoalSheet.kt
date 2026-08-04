package com.unifinanzas.mobile.ui.screens.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.unifinanzas.mobile.data.remote.dto.GoalResponse
import com.unifinanzas.mobile.ui.components.UniFinanzasDialog
import com.unifinanzas.mobile.ui.theme.AccentMint
import com.unifinanzas.mobile.ui.theme.ExpenseCoral
import com.unifinanzas.mobile.util.goalTypeLabel
import java.math.BigDecimal
import java.time.LocalDate

private val GOAL_TYPES = listOf("ACADEMIC", "PERSONAL", "WORK", "FINANCIAL", "SOCIAL")
private val PERIODS = listOf(1 to "1 mes", 3 to "3 meses", 6 to "6 meses", 12 to "1 año")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalSheet(
    /** Null = creating a new goal. Non-null = editing this one (pre-fills every field). */
    existingGoal: GoalResponse? = null,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, goalType: String, targetAmount: BigDecimal, targetDate: String) -> Unit
) {
    val isEditing = existingGoal != null

    var name by remember { mutableStateOf(existingGoal?.name ?: "") }
    var goalType by remember { mutableStateOf(existingGoal?.goalType ?: "PERSONAL") }
    var amountText by remember { mutableStateOf(existingGoal?.targetAmount?.toPlainString() ?: "") }
    // null while editing means "keep the goal's current date" until a period chip is tapped.
    var months by remember { mutableStateOf(if (isEditing) null else 3) }
    var error by remember { mutableStateOf<String?>(null) }

    UniFinanzasDialog(onDismissRequest = onDismiss) {
        Column {
            Text(if (isEditing) "Editar meta" else "Nueva meta de ahorro", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre (ej. Bicicleta nueva)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )

            Spacer(Modifier.height(16.dp))
            Text("Categoría", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GOAL_TYPES) { option ->
                    FilterChip(
                        selected = goalType == option,
                        onClick = { goalType = option },
                        label = { Text(goalTypeLabel(option)) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentMint.copy(alpha = 0.25f))
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Monto objetivo") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )

            Spacer(Modifier.height(16.dp))
            Text(
                if (isEditing) "¿Cambiar la fecha? (opcional, actual: ${existingGoal?.targetDate})"
                else "¿Para cuándo?",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PERIODS.forEach { (value, label) ->
                    FilterChip(
                        selected = months == value,
                        onClick = { months = value },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentMint.copy(alpha = 0.25f))
                    )
                }
            }

            error?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = ExpenseCoral, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    val amount = try { BigDecimal(amountText.replace(",", ".")) } catch (e: NumberFormatException) { null }
                    when {
                        name.isBlank() -> error = "Ingresa un nombre para la meta"
                        amount == null || amount <= BigDecimal.ZERO -> error = "Ingresa un monto válido"
                        else -> {
                            error = null
                            val targetDate = months?.let { LocalDate.now().plusMonths(it.toLong()).toString() }
                                ?: existingGoal?.targetDate
                                ?: LocalDate.now().plusMonths(3).toString()
                            onSave(name.trim(), goalType, amount, targetDate)
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentMint, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.height(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text(if (isEditing) "Actualizar meta" else "Crear meta", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentMint,
    cursorColor = AccentMint,
    focusedLabelColor = AccentMint
)
