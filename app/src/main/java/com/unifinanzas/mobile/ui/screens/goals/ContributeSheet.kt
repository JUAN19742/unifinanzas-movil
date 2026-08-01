package com.unifinanzas.mobile.ui.screens.goals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.unifinanzas.mobile.data.remote.dto.TransactionResponse
import com.unifinanzas.mobile.ui.components.UniFinanzasDialog
import com.unifinanzas.mobile.ui.theme.AccentMint
import com.unifinanzas.mobile.ui.theme.ExpenseCoral
import com.unifinanzas.mobile.util.toCurrencyString
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContributeSheet(
    incomeTransactions: List<TransactionResponse>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (transactionId: Long, amount: BigDecimal) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<TransactionResponse?>(null) }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    UniFinanzasDialog(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
            Text("Aportar a esta meta", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "El aporte sale de una transacción de ingreso que ya registraste.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            if (incomeTransactions.isEmpty()) {
                Text(
                    "Todavía no tienes transacciones de tipo Ingreso. Registra una primero en la pestaña Transacciones.",
                    color = ExpenseCoral,
                    style = MaterialTheme.typography.bodyMedium
                )
                return@Column
            }

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = selected?.let { "${it.category} — ${it.amount.toCurrencyString()}" } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Transacción de origen") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    colors = fieldColors()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    incomeTransactions.forEach { transaction ->
                        DropdownMenuItem(
                            text = { Text("${transaction.category} — ${transaction.amount.toCurrencyString()}") },
                            onClick = {
                                selected = transaction
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Monto a aportar") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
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
                    val amount = try { BigDecimal(amountText.replace(",", ".")) } catch (e: NumberFormatException) { null }
                    val transactionId = selected?.id
                    when {
                        transactionId == null -> error = "Elige de qué transacción sale el aporte"
                        amount == null || amount <= BigDecimal.ZERO -> error = "Ingresa un monto válido"
                        else -> {
                            error = null
                            onSave(transactionId, amount)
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
                    Text("Aportar", fontWeight = FontWeight.SemiBold)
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
