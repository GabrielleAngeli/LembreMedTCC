package br.ifsp.lembremed.features.assistedprogressdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationHistoryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationStatusBottomSheet(
    sheetState: SheetState,
    selectedItem: MedicationHistoryItem?,
    medicationName: String,
    isCurrentUserAssisted: Boolean,
    onDismiss: () -> Unit,
    onMarkAsTaken: (MedicationHistoryItem) -> Unit,
    onMarkAsMissed: (MedicationHistoryItem) -> Unit
) {
    if (selectedItem != null) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Título
                Text(
                    text = medicationName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Informações do medicamento
                Text(
                    text = "${selectedItem.dayOfWeek}, ${selectedItem.date}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )

                Text(
                    text = "Horário: ${selectedItem.scheduledTime}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                Text(
                    text = "${selectedItem.dose} comprimido(s)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Status atual:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                StatusChip(
                    status = selectedItem.status,
                    takenTime = selectedItem.takenTime
                )

                Spacer(modifier = Modifier.height(24.dp))

                HorizontalDivider()

                Spacer(modifier = Modifier.height(16.dp))

                if (!isCurrentUserAssisted) {
                    Text(
                        text = "Apenas o assistido pode alterar o status do medicamento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                } else {
                    Text(
                        text = "Alterar status:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onMarkAsTaken(selectedItem)
                                onDismiss()
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8F5E9)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Marcar como tomado",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "Marcar como tomado",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Botão Marcar como Não Tomado
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onMarkAsMissed(selectedItem)
                                onDismiss()
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Marcar como não tomado",
                                tint = Color(0xFFE57373),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "Marcar como não tomado",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFC62828)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String, takenTime: String?) {
    Row(
        modifier = Modifier
            .background(
                color = when (status) {
                    "Taken" -> Color(0xFFE8F5E9)
                    "Missed" -> Color(0xFFFFEBEE)
                    else -> Color.LightGray.copy(alpha = 0.3f)
                },
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = when (status) {
                "Taken" -> Icons.Default.Check
                "Missed" -> Icons.Default.Close
                else -> Icons.Default.Close
            },
            contentDescription = null,
            tint = when (status) {
                "Taken" -> Color(0xFF4CAF50)
                "Missed" -> Color(0xFFE57373)
                else -> Color.Gray
            },
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = when (status) {
                    "Taken" -> "Tomado"
                    "Missed" -> "Não tomado"
                    else -> "Pendente"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = when (status) {
                    "Taken" -> Color(0xFF2E7D32)
                    "Missed" -> Color(0xFFC62828)
                    else -> Color.Gray
                }
            )
            if (status == "Taken" && takenTime != null) {
                Text(
                    text = "às $takenTime",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}
