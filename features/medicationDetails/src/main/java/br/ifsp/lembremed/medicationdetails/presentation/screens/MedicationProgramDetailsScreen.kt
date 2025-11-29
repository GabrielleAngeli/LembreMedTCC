package br.ifsp.lembremed.medicationdetails.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembred.core.ui.components.Header
import br.ifsp.lembremed.medicationdetails.presentation.components.AppColors
import br.ifsp.lembremed.medicationdetails.presentation.components.Dimens
import br.ifsp.lembremed.medicationdetails.presentation.components.DoseDialog
import br.ifsp.lembremed.medicationdetails.presentation.components.DoseSelectionRow
import br.ifsp.lembremed.medicationdetails.presentation.components.ErrorMessage
import br.ifsp.lembremed.medicationdetails.presentation.components.SectionTitle
import br.ifsp.lembremed.medicationdetails.presentation.components.SuccessMessage
import br.ifsp.lembremed.medicationdetails.presentation.components.TimeDialog
import br.ifsp.lembremed.medicationdetails.presentation.components.TimeSelectionCard
import br.ifsp.lembremed.medicationdetails.presentation.components.WeekdaysCard
import br.ifsp.lembremed.medicationdetails.presentation.components.WeekdaysDialog
import br.ifsp.lembremed.medicationdetails.presentation.state.MedicationProgramEvent
import br.ifsp.lembremed.medicationdetails.presentation.state.NavigationEvent
import br.ifsp.lembremed.medicationdetails.presentation.viewmodel.MedicationProgramViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Tela de programação de detalhes do medicamento
 *
 * Esta tela permite ao usuário configurar a programação de um medicamento,
 * incluindo dias da semana, duração do tratamento, horários e dosagem.
 *
 * @param medicationId ID do medicamento
 * @param userId ID do usuário
 * @param onBackClick Callback para quando o botão de voltar for clicado
 * @param viewModel ViewModel da tela (injetado via Koin)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationProgramDetailsScreen(
    medicationId: String,
    userId: String,
    onBackClick: () -> Unit,
    viewModel: MedicationProgramViewModel = koinViewModel()
) {
    // Estados para controlar os diálogos de edição
    var showStartTimeDialog by remember { mutableStateOf(false) }
    var showEndTimeDialog by remember { mutableStateOf(false) }
    var showDoseDialog by remember { mutableStateOf(false) }
    var showWeekdaysDialog by remember { mutableStateOf(false) }

    // Estado da UI obtido do ViewModel
    val uiState = viewModel.uiState

    // Observar eventos de navegação
    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is NavigationEvent.NavigateBack -> onBackClick()
            }
        }
    }

    // Lista dos dias da semana
    val daysOfWeek = listOf(
        "Todo domingo", "Toda segunda", "Toda terça",
        "Toda quarta", "Toda quinta", "Toda sexta", "Todo sábado"
    )

    // Efeito para carregar os dados iniciais
    LaunchedEffect(medicationId) {
        viewModel.loadInitialData(userId, medicationId)
    }

    Scaffold(
        topBar = { Header(title = "Programação de medicação", onBackClick = onBackClick) },
        containerColor = AppColors.Background,
        bottomBar = {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32),
                    disabledContainerColor = Color.Gray
                ),
                enabled = uiState.hasUnsavedChanges,
                onClick = {
                    viewModel.onEvent(MedicationProgramEvent.SaveSchedule(userId, medicationId))
                }
            ) {
                Text(
                    text = "Salvar alterações",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.DefaultPadding)
            ) {
                // Seção de Dias da Semana
                SectionTitle("Detalhes dos dias")
                WeekdaysCard(
                    selectedWeekdays = uiState.selectedWeekdays,
                    onEditClick = { showWeekdaysDialog = true }
                )
                Spacer(modifier = Modifier.height(Dimens.SpacerHeight))

                SectionTitle("Detalhes do horário")

                // Horário
                TimeSelectionCard(
                    time = uiState.startTime,
                    onEditClick = { showStartTimeDialog = true }
                )

                Spacer(modifier = Modifier.height(Dimens.SpacerHeight))
                // Seção de Detalhes do lembrete
                SectionTitle("Detalhes da dosagem")

                // Dose
                DoseSelectionRow(
                    selectedDose = uiState.selectedDose,
                    onEditClick = { showDoseDialog = true }
                )

                // Mensagens de feedback
                uiState.successMessage?.let { message ->
                    Spacer(modifier = Modifier.height(Dimens.SpacerHeight))
                    SuccessMessage(message = message) {
                        viewModel.onEvent(MedicationProgramEvent.ClearMessages)
                    }
                }

                uiState.error?.let { errorMessage ->
                    Spacer(modifier = Modifier.height(Dimens.SpacerHeight))
                    ErrorMessage(message = errorMessage) {
                        viewModel.onEvent(MedicationProgramEvent.ClearMessages)
                    }
                }

                // Adicionar espaço extra no final para evitar que o conteúdo fique escondido atrás do FAB
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Diálogos
        if (showDoseDialog) {
            DoseDialog(
                initialDose = uiState.selectedDose,
                onDoseSelected = {
                    viewModel.onEvent(MedicationProgramEvent.UpdateDose(it))
                },
                onDismiss = { showDoseDialog = false }
            )
        }

        if (showWeekdaysDialog) {
            WeekdaysDialog(
                daysOfWeek = daysOfWeek,
                selectedWeekdays = uiState.selectedWeekdays,
                onWeekdaysSelected = {
                    viewModel.onEvent(MedicationProgramEvent.UpdateWeekdays(it))
                },
                onDismiss = { showWeekdaysDialog = false }
            )
        }

        if (showStartTimeDialog) {
            TimeDialog(
                initialTime = uiState.startTime,
                onTimeSelected = {
                    viewModel.onEvent(MedicationProgramEvent.UpdateStartTime(it))
                },
                onDismiss = { showStartTimeDialog = false }
            )
        }

        if (showEndTimeDialog) {
            TimeDialog(
                initialTime = uiState.endTime,
                onTimeSelected = {
                    viewModel.onEvent(MedicationProgramEvent.UpdateEndTime(it))
                },
                onDismiss = { showEndTimeDialog = false }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedicationProgramDetailsScreenPreview() {
    MedicationProgramDetailsScreen(
        medicationId = "123",
        userId = "user123",
        onBackClick = {}
    )
}
