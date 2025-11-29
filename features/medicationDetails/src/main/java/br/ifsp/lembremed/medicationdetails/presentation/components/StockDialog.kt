package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Diálogo para edição da quantidade em estoque e threshold
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockDialog(
    initialQuantity: Int,
    initialThreshold: Int,
    onStockUpdated: (quantity: Int, threshold: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var quantity by remember { mutableStateOf(initialQuantity.toString()) }
    var threshold by remember { mutableStateOf(initialThreshold.toString()) }
    var quantityError by remember { mutableStateOf<String?>(null) }
    var thresholdError by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Atualizar estoque",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Informe a quantidade atual de medicamento e o valor mínimo para alerta",
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = quantity,
                onValueChange = {
                    quantity = it
                    quantityError = validateQuantity(it)
                },
                label = { Text("Quantidade atual") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = quantityError != null,
                modifier = Modifier.fillMaxWidth()
            )

            quantityError?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = threshold,
                onValueChange = {
                    threshold = it
                    thresholdError = validateThreshold(it)
                },
                label = { Text("Quantidade mínima para alerta") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = thresholdError != null,
                modifier = Modifier.fillMaxWidth()
            )

            thresholdError?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        val quantityVal = quantity.toIntOrNull() ?: 0
                        val thresholdVal = threshold.toIntOrNull() ?: 0

                        if (validateQuantity(quantity) == null && validateThreshold(threshold) == null) {
                            onStockUpdated(quantityVal, thresholdVal)
                            onDismiss()
                        }
                    },
                    modifier = Modifier.padding(start = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("Confirmar")
                }
            }

            // Espaço adicional para garantir que o conteúdo não fique sob o bottom sheet
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Valida a quantidade de estoque
 */
private fun validateQuantity(quantity: String): String? {
    return when {
        quantity.isBlank() -> "A quantidade não pode ser vazia"
        quantity.toIntOrNull() == null -> "Digite um número válido"
        quantity.toIntOrNull()!! < 0 -> "A quantidade não pode ser negativa"
        else -> null
    }
}

/**
 * Valida o threshold (valor mínimo para alerta)
 */
private fun validateThreshold(threshold: String): String? {
    return when {
        threshold.isBlank() -> "O valor mínimo não pode ser vazio"
        threshold.toIntOrNull() == null -> "Digite um número válido"
        threshold.toIntOrNull()!! < 0 -> "O valor mínimo não pode ser negativo"
        else -> null
    }
}