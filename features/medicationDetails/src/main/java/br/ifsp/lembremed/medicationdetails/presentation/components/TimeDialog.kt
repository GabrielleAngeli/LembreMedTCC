package br.ifsp.lembremed.medicationdetails.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeDialog(
    initialTime: String,
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // Extrair hora, minuto e período (AM/PM) do formato inicial (ex: "09:00 AM")
    val parts = initialTime.split(":")
    val hourPart = parts[0].toIntOrNull() ?: 9
    val minuteAndPeriod = parts[1].split(" ")
    val minutePart = minuteAndPeriod[0].toIntOrNull() ?: 0

    // Verificar explicitamente se é PM, caso contrário assume AM
    val isPM = minuteAndPeriod.getOrNull(1)?.contains("PM", ignoreCase = true) == true
    val isAMPart = !isPM

    var hour by remember { mutableIntStateOf(hourPart) }
    var minute by remember { mutableIntStateOf(minutePart) }
    var isAM by remember { mutableStateOf(isAMPart) }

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
                "Selecione o horário",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Seleção de hora
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = {
                        if (hour < 12) hour++ else hour = 1
                    }) {
                        Text("▲")
                    }

                    Text(
                        text = hour.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(onClick = {
                        if (hour > 1) hour-- else hour = 12
                    }) {
                        Text("▼")
                    }
                }

                Text(":", modifier = Modifier.padding(horizontal = 8.dp))

                // Seleção de minuto
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = {
                        if (minute < 59) minute++ else minute = 0
                    }) {
                        Text("▲")
                    }

                    Text(
                        text = minute.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(onClick = {
                        if (minute > 0) minute-- else minute = 59
                    }) {
                        Text("▼")
                    }
                }

                Spacer(modifier = Modifier.width(24.dp))

                // Seleção AM/PM
                Column {
                    FilterChip(
                        selected = isAM,
                        onClick = { isAM = true },
                        label = { Text("AM") },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    FilterChip(
                        selected = !isAM,
                        onClick = { isAM = false },
                        label = { Text("PM") },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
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
                        val formattedHour = hour.toString().padStart(2, '0')
                        val formattedMinute = minute.toString().padStart(2, '0')
                        val period = if (isAM) "AM" else "PM"
                        val timeString = "$formattedHour:$formattedMinute $period"
                        onTimeSelected(timeString)
                        onDismiss()
                    },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Confirmar")
                }
            }
        }
    }
}
