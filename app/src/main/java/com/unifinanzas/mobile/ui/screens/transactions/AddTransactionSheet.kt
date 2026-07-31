package com.unifinanzas.mobile.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.unifinanzas.mobile.data.remote.dto.TransactionResponse
import com.unifinanzas.mobile.ui.components.UniFinanzasDialog
import com.unifinanzas.mobile.ui.theme.AccentMint
import com.unifinanzas.mobile.ui.theme.ExpenseCoral
import java.math.BigDecimal
import java.time.LocalDate

/** Controlled options — the field is never free text, so the data stays clean and consistent. */
private val EXPENSE_CATEGORIES = listOf("Comida", "Transporte", "Entretenimiento", "Salud", "Educación", "Vivienda", "Otro")
private val INCOME_CATEGORIES = listOf("Sueldo", "Mesada", "Beca", "Venta", "Otro")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    /** Null = creating a new transaction. Non-null = editing this one (pre-fills every field). */
    existingTransaction: TransactionResponse? = null,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (category: String, type: String, amount: BigDecimal, date: String, description: String?) -> Unit
) {
    val isEditing = existingTransaction != null

    var type by remember { mutableStateOf(existingTransaction?.type ?: "EXPENSE") }
    var category by remember {
        mutableStateOf(existingTransaction?.category ?: EXPENSE_CATEGORIES.first())
    }
    var amountText by remember { mutableStateOf(existingTransaction?.amount?.toPlainString() ?: "") }
    var description by remember { mutableStateOf(existingTransaction?.description ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    val categoryOptions = if (type == "EXPENSE") EXPENSE_CATEGORIES else INCOME_CATEGORIES

    // Switching type can leave the previous category not valid for the new
    // list (e.g. "Sueldo" doesn't make sense for a Gasto) — reset it then.
    LaunchedEffect(type) {
        if (category !in categoryOptions) {
            category = categoryOptions.first()
        }
    }

    UniFinanzasDialog(onDismissRequest = onDismiss) {
        Column {
            Text(if (isEditing) "Editar transacción" else "Nueva transacción", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = type == "EXPENSE",
                    onClick = { type = "EXPENSE" },
                    label = { Text("Gasto") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ExpenseCoral.copy(alpha = 0.25f))
                )
                FilterChip(
                    selected = type == "INCOME",
                    onClick = { type = "INCOME" },
                    label = { Text("Ingreso") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentMint.copy(alpha = 0.25f))
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("Categoría", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categoryOptions) { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(option) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentMint.copy(alpha = 0.25f))
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Monto") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción (opcional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors()
            )

            error?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = ExpenseCoral, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    val amount = amountText.toBigDecimalOrNull()
                    when {
                        amount == null || amount <= BigDecimal.ZERO -> error = "Ingresa un monto válido"
                        else -> {
                            error = null
                            val date = existingTransaction?.date ?: LocalDate.now().toString()
                            onSave(category, type, amount, date, description.ifBlank { null })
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
                    Text(if (isEditing) "Actualizar" else "Guardar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun String.toBigDecimalOrNull(): BigDecimal? = try {
    BigDecimal(this.replace(",", "."))
} catch (e: NumberFormatException) {
    null
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentMint,
    cursorColor = AccentMint,
    focusedLabelColor = AccentMint
)
