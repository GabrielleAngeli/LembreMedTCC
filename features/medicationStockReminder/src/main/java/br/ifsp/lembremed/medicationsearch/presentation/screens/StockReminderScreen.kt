package br.ifsp.lembremed.medicationsearch.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.medicationsearch.presentation.components.DurationBottomSheet
import br.ifsp.lembremed.medicationsearch.presentation.components.DurationCard
import br.ifsp.lembremed.medicationsearch.presentation.components.ReminderSwitchCard
import br.ifsp.lembremed.medicationsearch.presentation.components.StockQuantityField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockReminderScreen(
    medicationName: String,
    assistedName: String,
    initialEnabled: Boolean = true,
    initialQuantity: Int = 10,
    initialLimit: Int = 8,
    onBack: () -> Unit,
    onSave: (Boolean, Int, Int, String, Long, Long?, Int?) -> Unit
) {
    var remindersEnabled by rememberSaveable { mutableStateOf(initialEnabled) }
    var quantity by rememberSaveable { mutableStateOf(initialQuantity.toString()) }
    var limit by rememberSaveable { mutableStateOf(initialLimit.toString()) }

    // Duration states
    var showDurationBottomSheet by rememberSaveable { mutableStateOf(false) }
    var durationType by rememberSaveable { mutableStateOf("sem_data") }
    var startDate by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var endDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var durationDays by rememberSaveable { mutableStateOf("") }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showStartDatePicker by rememberSaveable { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val startDatePickerState = rememberDatePickerState(initialSelectedDateMillis = startDate)
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cadastro de medicamento") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFCFE3CC)
                )
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    onSave(
                        remindersEnabled,
                        quantity.toIntOrNull() ?: 0,
                        limit.toIntOrNull() ?: 0,
                        durationType,
                        startDate,
                        endDate,
                        durationDays.toIntOrNull()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("Salvar", color = Color.White)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    "$medicationName\nMedicamento para $assistedName",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Text("Quer receber lembretes para repor seu estoque?", fontWeight = FontWeight.Bold)
            }

            item {
                ReminderSwitchCard(
                    enabled = remindersEnabled,
                    onEnabledChange = { remindersEnabled = it }
                )
            }

            item {
                Text("Duração do tratamento", fontWeight = FontWeight.Bold)
            }

            item {
                DurationCard(
                    durationType = durationType,
                    endDate = endDate,
                    durationDays = durationDays,
                    onClick = { showDurationBottomSheet = true }
                )
            }

            item {
                Text("Estoque atual")
            }

            item {
                StockQuantityField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = "Quantidade"
                )
            }

            item {
                Text("Você deseja receber a notificação para repor o estoque quando restar quantos comprimidos?")
            }

            item {
                StockQuantityField(
                    value = limit,
                    onValueChange = { limit = it },
                    label = "Limite"
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Duration Bottom Sheet
    if (showDurationBottomSheet) {
        DurationBottomSheet(
            sheetState = sheetState,
            durationType = durationType,
            durationDays = durationDays,
            startDate = startDate,
            onDismiss = { showDurationBottomSheet = false },
            onDurationTypeChange = { durationType = it },
            onDurationDaysChange = { durationDays = it },
            onDatePickerClick = { showDatePicker = true },
            onStartDatePickerClick = { showStartDatePicker = true }
        )
    }

    // Date Picker Dialog for End Date
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        endDate = datePickerState.selectedDateMillis
                        showDatePicker = false
                        showDurationBottomSheet = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Date Picker Dialog for Start Date
    if (showStartDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        startDatePickerState.selectedDateMillis?.let {
                            startDate = it
                        }
                        showStartDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = startDatePickerState)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun StockReminderScreenPreview() {
    StockReminderScreen(
        medicationName = "Dorflex comprimidos",
        assistedName = "usuário assistido 1",
        onBack = {},
        onSave = { _, _, _, _, _, _, _ -> }
    )
}
