package br.ifsp.lembremed.medicationfrequency.presentation.screens

import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembred.core.ui.components.Header
import br.ifsp.lembremed.medicationfrequency.R
import br.ifsp.lembremed.medicationfrequency.presentation.components.AddAlarmComponent
import br.ifsp.lembremed.medicationfrequency.presentation.components.AlarmListComponent
import br.ifsp.lembremed.medicationfrequency.presentation.components.FrequencySelectionSection
import br.ifsp.lembremed.medicationfrequency.presentation.components.HeaderSection
import br.ifsp.lembremed.medicationfrequency.presentation.components.NextButton
import br.ifsp.lembremed.medicationfrequency.presentation.viewmodel.Alarm
import br.ifsp.lembremed.medicationfrequency.presentation.viewmodel.MedicationAlarmUiState
import br.ifsp.lembremed.medicationfrequency.presentation.viewmodel.MedicationAlarmViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationAlarmScreen(
    medicationName: String,
    assistedName: String,
    medicationId: String,
    userId: String,
    uiState: MedicationAlarmUiState,
    alarms: List<Alarm>,
    onAddAlarmClick: () -> Unit,
    hour: Int,
    minute: Int,
    isAM: Boolean,
    days: List<String>,
    dose: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onIsAMChange: (Boolean) -> Unit,
    onDayToggle: (String) -> Unit,
    onDoseChange: (Int) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onNextScreen: () -> Unit,
    onDeleteCompartment: () -> Unit,
    viewModel: MedicationAlarmViewModel = koinViewModel(),
) {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val callback = remember {
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                onDeleteCompartment()
                onBack()
            }
        }
    }

    DisposableEffect(Unit) {
        dispatcher?.addCallback(callback)
        onDispose {
            callback.remove()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.setMedicationAndUser(medicationId, userId)
    }

    Scaffold(
        topBar = {
            Header(
                title = stringResource(R.string.medication_registration_title),
                onBackClick = onBack
            )
        },
        bottomBar = {
            if (uiState is MedicationAlarmUiState.ShowAlarmList) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    NextButton(
                        navigateToNextScreen = onNextScreen,
                        enabled = alarms.isNotEmpty()
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = onCancel) {
                        Text("Cancelar")
                    }
                    Button(onClick = onSave) {
                        Text("Salvar")
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is MedicationAlarmUiState.ShowAlarmList -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        HeaderSection(medicationName, assistedName)
                        FrequencySelectionSection(
                            onAddAlarmClick = { onAddAlarmClick() }
                        )
                        AlarmListComponent(alarms, onNextScreen = onNextScreen)
                    }
                }

                is MedicationAlarmUiState.ShowAddAlarm -> {
                    AddAlarmComponent(
                        hour = hour,
                        minute = minute,
                        isAM = isAM,
                        days = days,
                        dose = dose,
                        onHourChange = onHourChange,
                        onMinuteChange = onMinuteChange,
                        onIsAMChange = onIsAMChange,
                        onDayToggle = onDayToggle,
                        onDoseChange = onDoseChange,
                        onCancel = onCancel,
                        onSave = onSave
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun MedicationAlarmScreenPreview() {
    MedicationAlarmScreen(
        medicationName = "Dorflex comprimidos",
        assistedName = "Usuário Assistido 1",
        uiState = MedicationAlarmUiState.ShowAlarmList,
        alarms = listOf(
            Alarm(6, 30, true, listOf("Todo domingo")),
            Alarm(7, 0, false, listOf("Toda segunda"))
        ),
        onAddAlarmClick = {},
        hour = 6,
        minute = 30,
        isAM = true,
        days = listOf(),
        dose = 1,
        onHourChange = {},
        onMinuteChange = {},
        onIsAMChange = {},
        onDayToggle = {},
        onDoseChange = {},
        onCancel = {},
        onSave = {},
        onBack = {},
        onDeleteCompartment = {},
        onNextScreen = {},
        medicationId = "",
        userId = ""
    )
}