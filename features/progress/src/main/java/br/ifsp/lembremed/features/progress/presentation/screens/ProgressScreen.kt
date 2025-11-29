package br.ifsp.lembremed.features.progress.presentation.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.features.assistedprogressdetails.presentation.screens.AssistedProgressDetailsScreen
import br.ifsp.lembremed.features.progress.presentation.components.WeekProgressCard
import br.ifsp.lembremed.features.progress.presentation.viewmodel.ProgressViewModel
import org.koin.androidx.compose.koinViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProgressScreen(
    paddingValues: PaddingValues,
    assistedId: String? = null,
    viewModel: ProgressViewModel = koinViewModel()
) {
    LaunchedEffect(assistedId) {
        if (assistedId != null) {
            viewModel.loadMedicationsForAssisted(assistedId)
        }
    }

    val medications by viewModel.medications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showDetails by remember { mutableStateOf(false) }
    var selectedMedicationId by remember { mutableStateOf<String?>(null) }
    var selectedMedicationName by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
        AnimatedVisibility(
            visible = !showDetails,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(durationMillis = 400)
            ) + fadeIn(animationSpec = tween(durationMillis = 400)),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(durationMillis = 400)
            ) + fadeOut(animationSpec = tween(durationMillis = 400))
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "Meu Progresso",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 16.dp),
                        color = Color(0xff635C5C),
                        thickness = 1.dp
                    )
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (medications.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhum medicamento encontrado",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        items(medications) { medication ->
                            WeekProgressCard(
                                medicationName = medication.medicationName,
                                medicationTimes = medication.medicationTimes,
                                dailyHistory = medication.dailyHistory,
                                onClick = {
                                    selectedMedicationId = medication.medicationId
                                    selectedMedicationName = medication.medicationName
                                    showDetails = true
                                }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showDetails && selectedMedicationId != null && selectedMedicationName != null,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(durationMillis = 400)
            ) + fadeIn(animationSpec = tween(durationMillis = 400)),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(durationMillis = 400)
            ) + fadeOut(animationSpec = tween(durationMillis = 400))
        ) {
            if (selectedMedicationId != null && selectedMedicationName != null) {
                AssistedProgressDetailsScreen(
                    paddingValues = PaddingValues(0.dp),
                    medicationId = selectedMedicationId!!,
                    medicationName = selectedMedicationName!!,
                    assistedId = assistedId,
                    onBackClick = {
                        showDetails = false
                        selectedMedicationId = null
                        selectedMedicationName = null
                    }
                )
            }
        }
    }
}
