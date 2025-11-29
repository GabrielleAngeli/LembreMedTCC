package br.ifsp.lembremed.medicationsearch.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DurationBottomSheet(
    sheetState: SheetState,
    durationType: String,
    durationDays: String,
    startDate: Long,
    onDismiss: () -> Unit,
    onDurationTypeChange: (String) -> Unit,
    onDurationDaysChange: (String) -> Unit,
    onDatePickerClick: () -> Unit,
    onStartDatePickerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                "Duração",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                "Detalhes da duração",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Data de início - agora clicável
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                OutlinedTextField(
                    value = SimpleDateFormat("dd 'de' MMM. 'de' yyyy", Locale("pt", "BR")).format(Date(startDate)),
                    onValueChange = {},
                    label = { Text("Data de início") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { onStartDatePickerClick() }
                )
            }

            // Opção: Sem data de término
            DurationOption(
                text = "Sem data de término",
                isSelected = durationType == "sem_data",
                onClick = { onDurationTypeChange("sem_data") }
            )

            // Opção: Até a data
            DurationOption(
                text = "Até a data",
                isSelected = durationType == "ate_data",
                onClick = {
                    onDurationTypeChange("ate_data")
                    onDatePickerClick()
                }
            )

            // Opção: Por X dias
            DurationOption(
                text = "Por X dias",
                isSelected = durationType == "por_x_dias",
                onClick = { onDurationTypeChange("por_x_dias") }
            )

            // Campo para inserir dias se "Por X dias" estiver selecionado
            if (durationType == "por_x_dias") {
                OutlinedTextField(
                    value = durationDays,
                    onValueChange = onDurationDaysChange,
                    label = { Text("Número de dias") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 16.dp)
                )
            }

            // Botão OK
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 32.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32)
                )
            ) {
                Text("OK", color = Color.White)
            }
        }
    }
}

@Composable
private fun DurationOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text)
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selecionado",
                tint = Color(0xFF2E7D32)
            )
        }
    }
}
