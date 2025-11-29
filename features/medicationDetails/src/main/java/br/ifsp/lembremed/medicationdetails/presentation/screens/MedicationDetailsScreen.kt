package br.ifsp.lembremed.medicationdetails.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.ifsp.lembred.core.ui.components.Header
import br.ifsp.lembremed.medicationdetails.presentation.components.DetailCard
import br.ifsp.lembremed.medicationdetails.presentation.components.StockDialog
import br.ifsp.lembremed.medicationdetails.presentation.viewmodel.MedicationDetailsViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationDetailsScreen(
    medicationId: String,
    userId: String,
    onBackClick: () -> Unit,
    onDeleteSuccess: () -> Unit,
    onNavigateToProgramDetails: (String, String) -> Unit = { _, _ -> },
    viewModel: MedicationDetailsViewModel = koinViewModel()
) {
    val medicationDetails = viewModel.medicationDetails
    val isLoading = viewModel.isLoading
    val error = viewModel.error
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showStockDialog by remember { mutableStateOf(false) }

    LaunchedEffect(medicationId) {
        viewModel.loadMedicationDetails(userId, medicationId)
    }

    Scaffold(
        topBar = {
            Header(
                title = "Detalhes do medicamento",
                onBackClick = { onBackClick() }
            )
        },
        containerColor = Color(0xFFF8F8F8)
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Erro ao carregar detalhes: $error",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            medicationDetails?.let { details ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    DetailCard(
                        title = details.name,
                        onClick = { onNavigateToProgramDetails(userId, medicationId) },
                        content = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Text(
                                    text = details.recommendations,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }
                    )

                    // Card de estoque
                    DetailCard(
                        title = "Estoque",
                        onClick = { showStockDialog = true },
                        content = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (details.stockQuantity <= details.threshold)
                                            Color(0xFFFFCCCC)
                                        else
                                            Color.White
                                    )
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "${details.stockQuantity} comprimido(s) restante",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (details.stockQuantity <= details.threshold) Color.Red else Color.Unspecified
                                )
                            }
                        }
                    )

                    // Card de alarmes
                    val context = LocalContext.current

                    DetailCard(
                        title = "Configurações de alarme",
                        onClick = {
                            Toast.makeText(context, "Funcionalidade em construção", Toast.LENGTH_SHORT).show()
                        },
                        content = {
                            Text(
                                text = if (details.alarmsEnabled)
                                    "Os alertas críticos estão ativados"
                                else
                                    "Os alertas estão desativados",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Botão para excluir medicamento
                    Button(
                        onClick = { showDeleteConfirmDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Red
                        )
                    ) {
                        Text(
                            text = "Excluir medicamento",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Diálogo de confirmação de exclusão
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Excluir medicamento") },
            text = { Text("Tem certeza que deseja excluir este medicamento? Esta ação não pode ser desfeita.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMedication(userId, medicationId, onDeleteSuccess)
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo para edição de estoque
    if (showStockDialog) {
        StockDialog(
            initialQuantity = medicationDetails?.stockQuantity ?: 0,
            initialThreshold = medicationDetails?.threshold ?: 0,
            onStockUpdated = { newQuantity, newThreshold ->
                viewModel.updateStock(userId, medicationId, newQuantity, newThreshold)
                showStockDialog = false
            },
            onDismiss = { showStockDialog = false }
        )
    }
}
