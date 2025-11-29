package br.ifsp.lembremed.medicationfrequency.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun AddAlarmComponent(
    hour: Int,
    minute: Int,
    isAM: Boolean,
    days: List<String>,
    dose: Int = 1,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onIsAMChange: (Boolean) -> Unit,
    onDayToggle: (String) -> Unit,
    onDoseChange: (Int) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    val daysOfWeek = listOf(
        "Todo domingo", "Toda segunda", "Toda terça",
        "Toda quarta", "Toda quinta", "Toda sexta", "Todo sábado"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Cadastre o horário que o medicamento deve ser ingerido",
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
            item {
                Card(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(onClick = { if (hour < 12) onHourChange(hour + 1) }) {
                                    Text("▲")
                                }
                                Text(
                                    text = hour.toString(),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                IconButton(onClick = { if (hour > 1) onHourChange(hour - 1) }) {
                                    Text("▼")
                                }
                            }

                            Text(":", modifier = Modifier.padding(horizontal = 8.dp))

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(onClick = { if (minute < 59) onMinuteChange(minute + 1) }) {
                                    Text("▲")
                                }
                                Text(
                                    text = minute.toString().padStart(2, '0'),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                IconButton(onClick = { if (minute > 0) onMinuteChange(minute - 1) }) {
                                    Text("▼")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onIsAMChange(true) }
                                    .background(if (isAM) Color.LightGray else Color.Transparent)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("AM")
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onIsAMChange(false) }
                                    .background(if (!isAM) Color.LightGray else Color.Transparent)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("PM")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Text("Quantidade de comprimidos", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(onClick = { if (dose > 1) onDoseChange(dose - 1) }) {
                                Text("-", style = MaterialTheme.typography.headlineMedium)
                            }

                            Text(
                                text = "$dose comprimido${if (dose > 1) "s" else ""}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            IconButton(onClick = { onDoseChange(dose + 1) }) {
                                Text("+", style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Text("Selecione os dias da semana", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(daysOfWeek) { day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(
                            width = 1.dp,
                            color = if (days.contains(day)) MaterialTheme.colorScheme.primary else Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onDayToggle(day) }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(day)
                    if (days.contains(day)) {
                        Box(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(4.dp)
                        ) {
                            Text("✓", color = Color.White)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun AddAlarmScreenPreview() {
    AddAlarmComponent(
        hour = 6,
        minute = 10,
        isAM = true,
        days = listOf("Todo domingo"),
        onHourChange = {},
        onMinuteChange = {},
        onIsAMChange = {},
        onDayToggle = {},
        onDoseChange = {},
        onCancel = {},
        onSave = {}
    )
}