package br.ifsp.lembremed.features.assistedhome.presentation.screens

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ifsp.lembremed.features.assistedhome.domain.model.Medication
import br.ifsp.lembremed.features.assistedhome.presentation.components.AssistedHomeLoadingList
import br.ifsp.lembremed.features.assistedhome.presentation.components.AssistedHomePlaceholderNoMedications
import br.ifsp.lembremed.features.assistedhome.presentation.components.AssistedMedicationList
import br.ifsp.lembremed.features.assistedhome.presentation.components.MedicationDetailBottomSheet
import br.ifsp.lembremed.features.assistedhome.presentation.viewmodel.AssistedHomeViewModel
import br.ifsp.lembremed.features.progress.presentation.screens.ProgressScreen
import br.ifsp.lembremed.features.assistedtreatment.presentation.screens.AssistedTreatmentScreen
import org.koin.androidx.compose.koinViewModel
import org.threeten.bp.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistedHomeScreen(
    initialMedicationIdToShow: String? = null,
    onNavigateToSettings: () -> Unit = {},
    viewModel: AssistedHomeViewModel = koinViewModel(),
    shouldRefreshUserData: Boolean = false
) {
    val context = LocalContext.current

    BackHandler {
        (context as? Activity)?.finish()
    }

    LaunchedEffect(shouldRefreshUserData) {
        if (shouldRefreshUserData) {
            viewModel.refreshUserName()
        }
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        val activity = context as? Activity
        val lifecycleOwner = activity as? androidx.lifecycle.LifecycleOwner
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.refreshMedications()
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)

        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }

    val userName by viewModel.userName.collectAsState()
    val medsToday by viewModel.medicationsToday.collectAsState()
    val medsTomorrow by viewModel.medicationsTomorrow.collectAsState()
    val isLoading by viewModel.isLoadingMedications.collectAsState()

    var showMedicationModal by remember { mutableStateOf(false) }
    var selectedMedication by remember { mutableStateOf<Medication?>(null) }
    var hasProcessedInitialId by remember { mutableStateOf(false) }

    LaunchedEffect(initialMedicationIdToShow) {
        if (initialMedicationIdToShow != null && !hasProcessedInitialId) {
            hasProcessedInitialId = true

            var attempts = 0
            while (isLoading && attempts < 50) {
                kotlinx.coroutines.delay(100)
                attempts++
            }

            val currentHasMedications = medsToday.isNotEmpty() || medsTomorrow.isNotEmpty()

            if (!currentHasMedications) {
                return@LaunchedEffect
            }

            val medicationToday = medsToday.find { med ->
                val medIdBase = med.id.substringBefore("_")
                medIdBase == initialMedicationIdToShow || med.id == initialMedicationIdToShow
            }

            val medicationTomorrow = if (medicationToday == null) {
                medsTomorrow.find { med ->
                    val medIdBase = med.id.substringBefore("_")
                    medIdBase == initialMedicationIdToShow || med.id == initialMedicationIdToShow
                }
            } else null

            when {
                medicationToday != null -> {
                    selectedMedication = medicationToday
                    showMedicationModal = true
                }
                medicationTomorrow != null -> {
                    selectedMedication = medicationTomorrow
                    showMedicationModal = true
                }
            }
        }
    }

    LaunchedEffect(initialMedicationIdToShow) {
        if (initialMedicationIdToShow == null) {
            hasProcessedInitialId = false
        }
    }

    val hasMedications = medsToday.isNotEmpty() || medsTomorrow.isNotEmpty()

    var selectedItem by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Olá, $userName",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xff635C5C)
                    )
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToSettings,
                        content = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Configurações",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Hoje") },
                    label = { Text("Hoje") },
                    selected = selectedItem == 0,
                    onClick = { selectedItem = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Progresso") },
                    label = { Text("Progresso") },
                    selected = selectedItem == 1,
                    onClick = { selectedItem = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Tratamento") },
                    label = { Text("Tratamento") },
                    selected = selectedItem == 2,
                    onClick = { selectedItem = 2 }
                )
            }
        }
    ) { paddingValues ->
        when (selectedItem) {
            0 -> {
                // Conteúdo atual da tela Home
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Meu tratamento",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 16.dp),
                        color = Color(0xff635C5C),
                        thickness = 1.dp
                    )

                    when {
                        isLoading -> {
                            AssistedHomeLoadingList(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 16.dp)
                            )
                        }

                        !hasMedications -> {
                            AssistedHomePlaceholderNoMedications(
                                paddingValues = paddingValues,
                                text = "Não há medicamentos cadastrados para você."
                            )
                        }

                        else -> {
                            AssistedMedicationList(
                                today = medsToday,
                                tomorrow = medsTomorrow,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 16.dp),
                                onMedicationClick = { medicationIdWithPrefix ->

                                    val isForTomorrow = medicationIdWithPrefix.startsWith("TOMORROW_")

                                    val medicationId = if (isForTomorrow) {
                                        medicationIdWithPrefix.substringAfter("TOMORROW_")
                                    } else {
                                        medicationIdWithPrefix
                                    }

                                    val medication = if (isForTomorrow) {
                                        medsTomorrow.find { it.id == medicationId }
                                    } else {
                                        medsToday.find { it.id == medicationId }
                                    }

                                    medication?.let {
                                        selectedMedication = it
                                        showMedicationModal = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
            1 -> {
                // Tela de Progresso
                ProgressScreen(paddingValues = paddingValues)
            }
            2 -> {
                // Tela de Tratamento
                AssistedTreatmentScreen(paddingValues = paddingValues)
            }
        }

        selectedMedication?.let { medication ->
            if (showMedicationModal) {
                val today = LocalDate.now()
                val tomorrow = today.plusDays(1)
                val isForTomorrow = medication.date == tomorrow

                // Buscar o medicamento atualizado da lista observável para garantir que temos os dados mais recentes
                val updatedMedication = if (isForTomorrow) {
                    medsTomorrow.find { it.id == medication.id } ?: medication
                } else {
                    medsToday.find { it.id == medication.id } ?: medication
                }

                MedicationDetailBottomSheet(
                    medication = updatedMedication,
                    onDismiss = {
                        showMedicationModal = false
                        selectedMedication = null
                    },
                    onConfirm = { medicationId ->
                        if (!isForTomorrow) {
                            viewModel.markMedicationAsTakenOffline(updatedMedication)
                        }
                        showMedicationModal = false
                        selectedMedication = null
                    },
                    isForTomorrow = isForTomorrow
                )
            }
        }
    }
}
