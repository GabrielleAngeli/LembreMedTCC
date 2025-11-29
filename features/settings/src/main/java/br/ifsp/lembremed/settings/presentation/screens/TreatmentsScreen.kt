package br.ifsp.lembremed.settings.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.ifsp.lembred.core.ui.components.Header
import br.ifsp.lembremed.settings.R
import br.ifsp.lembremed.settings.data.model.Assisted
import br.ifsp.lembremed.settings.data.model.TreatmentAlarm
import br.ifsp.lembremed.settings.presentation.components.TreatmentCard
import br.ifsp.lembremed.settings.presentation.components.TreatmentsDropDownMenu
import br.ifsp.lembremed.settings.presentation.state.TreatmentsUiState
import br.ifsp.lembremed.settings.presentation.viewmodel.TreatmentsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentsScreen(
    onBackClick: () -> Unit = {},
    onNavigateToMedicationDetails: (String, String) -> Unit = { _, _ -> },
    viewModel: TreatmentsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val navigationEvent by viewModel.navigationEvent.collectAsState()

    // Observar eventos de navegação
    LaunchedEffect(navigationEvent) {
        navigationEvent?.let { event ->
            when (event) {
                is TreatmentsViewModel.NavigationEvent.NavigateToMedicationDetails -> {
                    onNavigateToMedicationDetails(event.userId, event.medicationId)
                    viewModel.onNavigationHandled()
                }
            }
        }
    }

    TreatmentsContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onAssistedSelected = { viewModel.selectAssisted(it) },
        onTreatmentClick = { viewModel.navigateToMedicationDetails(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentsContent(
    uiState: TreatmentsUiState,
    onBackClick: () -> Unit = {},
    onAssistedSelected: (Assisted) -> Unit = {},
    onTreatmentClick: (TreatmentAlarm) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Header(
            title = stringResource(R.string.treatments),
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error,
                    textAlign = TextAlign.Center,
                    color = Color.Red,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            } else if (uiState.assistedList.isEmpty()) {
                Text(
                    text = "Nenhum assistido encontrado. Cadastre um assistido para visualizar os tratamentos.",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                TreatmentsDropDownMenu(
                    assistidos = uiState.assistedList,
                    selectedAssisted = uiState.selectedAssisted,
                    onAssistedSelected = onAssistedSelected
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Exibição dos tratamentos
                val treatmentContent = if (uiState.isTreatmentsLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.treatmentsError != null) {
                    Text(
                        text = uiState.treatmentsError,
                        textAlign = TextAlign.Center,
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                } else if (uiState.treatmentList.isEmpty()) {
                    Text(
                        text = uiState.selectedAssisted?.let {
                            "Nenhum tratamento encontrado para ${it.name}"
                        } ?: "Selecione um assistido para visualizar os tratamentos",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    Column {
                        Text(
                            text = uiState.selectedAssisted?.let {
                                "Tratamentos de ${it.name}"
                            } ?: "",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        uiState.treatmentList.forEach { treatment ->
                            TreatmentCard(treatment = treatment, onTreatmentClick = onTreatmentClick)
                        }
                    }
                }

                treatmentContent
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TreatmentsScreenPreview() {
    val previewAssisted = Assisted(
        id = "1",
        name = "Maria Silva",
        email = "maria@email.com",
        phone = "(11) 99999-9999"
    )

    val previewTreatments = listOf(
        TreatmentAlarm(
            id = "alarm1",
            medicationId = "med1",
            userId = "1",
            am = true,
            days = "Todo domingo",
            dose = 1,
            hour = 7,
            minute = 0,
            medicationName = "Dipirona"
        ),
        TreatmentAlarm(
            id = "alarm2",
            medicationId = "med2",
            userId = "1",
            am = false,
            days = "Seg, Qua, Sex",
            dose = 2,
            hour = 8,
            minute = 30,
            medicationName = "Paracetamol"
        )
    )

    val previewUiState = TreatmentsUiState(
        isLoading = false,
        assistedList = listOf(
            previewAssisted,
            Assisted(id = "2", name = "João Santos")
        ),
        selectedAssisted = previewAssisted,
        treatmentList = previewTreatments
    )

    // Usando a versão de conteúdo que não depende do Koin
    TreatmentsContent(uiState = previewUiState)
}
