package br.ifsp.lembremed.features.assistedprogressdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.ifsp.lembremed.features.assistedprogressdetails.domain.model.MedicationHistoryItem

@Composable
fun HistoryItemCard(
    item: MedicationHistoryItem,
    onClick: (MedicationHistoryItem) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick(item) },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coluna com data e dia da semana
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.dayOfWeek}, ${item.date}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${item.dose} comprimido(s)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            // Ícone de status
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = when (item.status) {
                            "Taken" -> Color(0xFF4CAF50)
                            "Missed" -> Color(0xFFE57373)
                            else -> Color.Gray.copy(alpha = 0.3f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (item.status) {
                    "Taken" -> {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Tomado",
                            tint = Color.White
                        )
                    }
                    "Missed" -> {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Não tomado",
                            tint = Color.White
                        )
                    }
                    else -> {
                        Text(
                            text = "?",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}
