package br.ifsp.lembremed.features.assistedprogressdetails.presentation.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationHistoryItem
import br.ifsp.lembremed.features.assistedprogressdetails.presentation.components.HistoryItemCard
import br.ifsp.lembremed.features.assistedprogressdetails.presentation.components.MedicationStatusBottomSheet
import br.ifsp.lembremed.features.assistedprogressdetails.presentation.viewmodel.AssistedProgressDetailsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AssistedProgressDetailsScreen(
    paddingValues: PaddingValues,
    medicationId: String,
    medicationName: String,
    assistedId: String? = null,
    viewModel: AssistedProgressDetailsViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val historyByMonth by viewModel.historyByMonth.collectAsState()
    val isCurrentUserAssisted by viewModel.isCurrentUserAssisted.collectAsState()

    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<MedicationHistoryItem?>(null) }
    val sheetState = rememberModalBottomSheetState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearHistory()
        }
    }

    LaunchedEffect(medicationId, assistedId) {
        viewModel.loadHistory(medicationId, medicationName, assistedId)
    }

    if (showBottomSheet && selectedItem != null) {
        MedicationStatusBottomSheet(
            sheetState = sheetState,
            selectedItem = selectedItem,
            medicationName = medicationName,
            isCurrentUserAssisted = isCurrentUserAssisted,
            onDismiss = {
                showBottomSheet = false
                selectedItem = null
            },
            onMarkAsTaken = { item ->
                val dateParts = item.date.split("/")
                val isoDate = "${dateParts[2]}-${dateParts[1]}-${dateParts[0]}"

                val takenDateTime = java.time.LocalDateTime.now()

                viewModel.updateMedicationStatus(
                    date = isoDate,
                    alarmId = item.alarmId,
                    status = "Taken",
                    scheduledTime = item.scheduledTime,
                    takenTime = takenDateTime
                )

                viewModel.loadHistory(medicationId, medicationName, assistedId)
            },
            onMarkAsMissed = { item ->
                val dateParts = item.date.split("/")
                val isoDate = "${dateParts[2]}-${dateParts[1]}-${dateParts[0]}"

                viewModel.updateMedicationStatus(
                    date = isoDate,
                    alarmId = item.alarmId,
                    status = "Missed",
                    scheduledTime = item.scheduledTime,
                    takenTime = null
                )

                viewModel.loadHistory(medicationId, medicationName, assistedId)
            }
        )
    }

    // Mostrar loading sempre que estiver carregando
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
            android.util.Log.d("AssistedProgressDetails", "Mostrando loading")
        }
    } else if (historyByMonth.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Nenhum histórico encontrado",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onBackClick() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = medicationName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 8.dp, top = 8.dp),
                        color = Color(0xff635C5C),
                        thickness = 1.dp
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    historyByMonth.forEach { monthGroup ->
                        item {
                            Text(
                                text = "${monthGroup.month} de ${monthGroup.year}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        items(monthGroup.items.size) { index ->
                            val item = monthGroup.items[index]
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                HistoryItemCard(
                                    item = item,
                                    onClick = {
                                        selectedItem = it
                                        showBottomSheet = true
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
